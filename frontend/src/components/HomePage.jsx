import React, { useState } from 'react';
import { Container, Paper, Typography, Button, Box, TextField, Alert, CircularProgress, Card, CardContent, Grid } from '@mui/material';
import { UploadFile as UploadIcon, Visibility as ViewIcon } from '@mui/icons-material';
import { documentAPI } from '../api/api';
import { Link } from 'react-router-dom';

const HomePage = ({ currentUser }) => {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
    setError('');
    setResult(null);
    setSuccess('');
  };

  const handleUpload = async () => {
    if (!file) {
      setError('Please select a file to upload');
      return;
    }

    if (!currentUser) {
      setError('Please log in to analyze documents');
      setTimeout(() => {
        window.location.href = '/login';
      }, 2000);
      return;
    }

    setUploading(true);
    setError('');
    setResult(null);

    const formData = new FormData();
    formData.append('file', file);
    formData.append('userId', currentUser.id);

    try {
      const response = await documentAPI.analyzeDocument(formData);

      setResult(response.data);
      setSuccess('Document analyzed successfully!');
      
      // Store the current user in localStorage if not already there
      if (currentUser) {
        localStorage.setItem('currentUser', JSON.stringify(currentUser));
      }
    } catch (err) {
      console.error('Upload error:', err);
      if (err.response) {
        // Server responded with error status
        if (err.response.status === 500) {
          setError('Server error: Failed to process document. Please check file format and try again.');
        } else if (err.response.status === 400) {
          setError('Bad request: Invalid file format or data.');
        } else if (err.response.status === 413) {
          setError('File too large! Maximum size is 10MB.');
        } else {
          setError(`Failed to analyze document (${err.response.status}). Please try again.`);
        }
      } else if (err.request) {
        // Request was made but no response received
        setError('Network error: Unable to connect to server. Please check your connection.');
      } else {
        // Something else happened
        setError('Failed to analyze document. Please try again.');
      }
    } finally {
      setUploading(false);
    }
  };

  const handleViewResult = () => {
    if (result) {
      window.location.href = `/analysis/${result.id}`;
    }
  };

  return (
    <Container maxWidth="lg">
      <Grid container spacing={3}>
        <Grid xs={12} md={8}>
          <Paper elevation={3} sx={{ p: 3, mb: 3 }}>
            <Typography variant="h4" gutterBottom align="center" color="primary">
              Plagiarism Detection System
            </Typography>
            <Typography variant="subtitle1" align="center" color="textSecondary" sx={{ mb: 3 }}>
              Upload your document to check for plagiarism against our database
            </Typography>

            <Box sx={{ mb: 3 }}>
              {!currentUser ? (
                <Alert severity="info" sx={{ mb: 2 }}>
                  Please <Link to="/login" style={{ textDecoration: 'underline' }}>log in</Link> to analyze documents.
                </Alert>
              ) : (
                <Alert severity="success" sx={{ mb: 2 }}>
                  Logged in as: {currentUser.username || currentUser.email}
                </Alert>
              )}
              
              <input
                accept=".pdf,.doc,.docx,.txt"
                style={{ display: 'none' }}
                id="raised-button-file"
                type="file"
                onChange={handleFileChange}
              />
              <label htmlFor="raised-button-file">
                <Button
                  variant="outlined"
                  component="span"
                  startIcon={<UploadIcon />}
                  fullWidth
                  sx={{ height: '56px' }}
                >
                  {file ? file.name : 'Choose Document File'}
                </Button>
              </label>
            </Box>

            {error && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {error}
              </Alert>
            )}

            {success && (
              <Alert severity="success" sx={{ mb: 2 }}>
                {success}
              </Alert>
            )}

            <Box sx={{ display: 'flex', gap: 2, mt: 2 }}>
              <Button
                variant="contained"
                color="primary"
                onClick={handleUpload}
                disabled={uploading || !file}
                fullWidth
              >
                {uploading ? <CircularProgress size={24} /> : 'Analyze Document'}
              </Button>
            </Box>
          </Paper>

          {result && (
            <Paper elevation={3} sx={{ p: 3 }}>
              <Typography variant="h6" gutterBottom>
                Analysis Results
              </Typography>
              
              <Card variant="outlined">
                <CardContent>
                  <Typography variant="h5" color="secondary" gutterBottom>
                    Plagiarism Score: {result.plagiarismPercentage !== undefined ? `${result.plagiarismPercentage.toFixed(2)}%` : 'N/A'}
                  </Typography>
                  
                  <Typography variant="body1" sx={{ mt: 1 }}>
                    <strong>Document:</strong> {result.documentName}
                  </Typography>
                  <Typography variant="body1">
                    <strong>Type:</strong> {result.documentType}
                  </Typography>
                  <Typography variant="body1">
                    <strong>Size:</strong> {(result.documentSize / 1024).toFixed(2)} KB
                  </Typography>
                  <Typography variant="body1">
                    <strong>Date:</strong> {result.createdAt ? new Date(result.createdAt).toLocaleString() : 'N/A'}
                  </Typography>
                  
                  <Box sx={{ mt: 2 }}>
                    <Button
                      variant="contained"
                      color="secondary"
                      startIcon={<ViewIcon />}
                      onClick={handleViewResult}
                    >
                      View Detailed Report
                    </Button>
                  </Box>
                </CardContent>
              </Card>
            </Paper>
          )}
        </Grid>
        
        <Grid xs={12} md={4}>
          <Paper elevation={3} sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom color="primary">
              About Plagiarism Detection
            </Typography>
            <Typography variant="body2" paragraph>
              Our advanced plagiarism detection system compares your document against millions of sources to identify similarities and potential plagiarism.
            </Typography>
            <Typography variant="body2" paragraph>
              Supported file formats: PDF, DOC, DOCX, TXT
            </Typography>
            <Typography variant="body2" paragraph>
              Maximum file size: 10MB
            </Typography>
            <Typography variant="body2" paragraph>
              The system uses multiple algorithms to calculate similarity scores and provides detailed reports highlighting matched content.
            </Typography>
          </Paper>

          <Paper elevation={3} sx={{ p: 3, mt: 3 }}>
            <Typography variant="h6" gutterBottom color="primary">
              Plagiarism Score Interpretation
            </Typography>
            <ul>
              <li style={{ marginBottom: '8px' }}>
                <strong>0-15%:</strong> Low risk - likely original content
              </li>
              <li style={{ marginBottom: '8px' }}>
                <strong>15-40%:</strong> Moderate risk - check flagged sections
              </li>
              <li style={{ marginBottom: '8px' }}>
                <strong>40-70%:</strong> High risk - significant portions may be plagiarized
              </li>
              <li>
                <strong>70%+:</strong> Very high risk - extensive plagiarism detected
              </li>
            </ul>
          </Paper>
        </Grid>
      </Grid>
    </Container>
  );
};

export default HomePage;