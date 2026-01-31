import React, { useState, useEffect } from 'react';
import { Container, Paper, Typography, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Button, Alert, CircularProgress, Chip, Box } from '@mui/material';
import { Visibility as ViewIcon } from '@mui/icons-material';
import { documentAPI } from '../api/api';
import { Link } from 'react-router-dom';

const AnalysisHistory = ({ userId }) => {
  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchAnalyses();
  }, [userId]);

  const fetchAnalyses = async () => {
    if (!userId) {
      setError('Please log in to view your analysis history');
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      const response = await documentAPI.getUserAnalyses(userId);
      setAnalyses(response.data);
    } catch (err) {
      console.error('Error fetching analyses:', err);
      setError('Failed to load analysis history. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const getPlagiarismLevel = (percentage) => {
    if (percentage === undefined) return 'unknown';
    if (percentage < 15) return 'low';
    if (percentage < 40) return 'medium';
    if (percentage < 70) return 'high';
    return 'very-high';
  };

  const getPlagiarismColor = (level) => {
    switch (level) {
      case 'low': return '#4caf50'; // Green
      case 'medium': return '#ff9800'; // Orange
      case 'high': return '#f44336'; // Red
      case 'very-high': return '#d32f2f'; // Dark Red
      default: return '#9e9e9e'; // Gray
    }
  };

  if (!userId) {
    return (
      <Container maxWidth="sm">
        <Paper elevation={3} sx={{ p: 3, mt: 5 }}>
          <Typography variant="h6" align="center" color="error">
            Please log in to view your analysis history
          </Typography>
          <Box sx={{ textAlign: 'center', mt: 2 }}>
            <Button variant="contained" component={Link} to="/login">
              Go to Login
            </Button>
          </Box>
        </Paper>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Paper elevation={3} sx={{ p: 3, mt: 3 }}>
        <Typography variant="h4" gutterBottom align="center" color="primary">
          Analysis History
        </Typography>
        
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {loading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', my: 4 }}>
            <CircularProgress />
          </Box>
        ) : (
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Document Name</TableCell>
                  <TableCell>Type</TableCell>
                  <TableCell align="right">Size (KB)</TableCell>
                  <TableCell align="center">Plagiarism Score</TableCell>
                  <TableCell align="right">Date</TableCell>
                  <TableCell align="center">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {analyses && analyses.length > 0 ? (
                  analyses.map((analysis) => {
                    const level = getPlagiarismLevel(analysis.plagiarismPercentage);
                    return (
                      <TableRow key={analysis.id}>
                        <TableCell>{analysis.documentName}</TableCell>
                        <TableCell>{analysis.documentType.toUpperCase()}</TableCell>
                        <TableCell align="right">{(analysis.documentSize / 1024).toFixed(2)}</TableCell>
                        <TableCell align="center">
                          <Chip
                            label={`${analysis.plagiarismPercentage !== undefined ? analysis.plagiarismPercentage.toFixed(2) : 'N/A'}%`}
                            sx={{ 
                              backgroundColor: getPlagiarismColor(level),
                              color: 'white',
                              fontWeight: 'bold'
                            }}
                          />
                        </TableCell>
                        <TableCell align="right">
                          {analysis.createdAt ? new Date(analysis.createdAt).toLocaleDateString() : 'N/A'}
                        </TableCell>
                        <TableCell align="center">
                          <Button
                            variant="contained"
                            size="small"
                            startIcon={<ViewIcon />}
                            component={Link}
                            to={`/analysis/${analysis.id}`}
                          >
                            View
                          </Button>
                        </TableCell>
                      </TableRow>
                    );
                  })
                ) : (
                  <TableRow>
                    <TableCell colSpan={6} align="center">
                      No analysis records found. Upload a document to get started.
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Paper>
    </Container>
  );
};

export default AnalysisHistory;