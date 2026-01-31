import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Container, Paper, Typography, Box, LinearProgress, Alert, Chip, Accordion, AccordionSummary, AccordionDetails, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, CircularProgress } from '@mui/material';
import { ExpandMore as ExpandMoreIcon } from '@mui/icons-material';
import { documentAPI } from '../api/api';

const AnalysisDetail = () => {
  const { id } = useParams();
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchAnalysisDetail();
  }, [id]);

  const fetchAnalysisDetail = async () => {
    try {
      setLoading(true);
      const response = await documentAPI.getAnalysisById(id);
      setAnalysis(response.data);
    } catch (err) {
      console.error('Error fetching analysis detail:', err);
      setError('Failed to load analysis details. Please try again.');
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

  if (loading) {
    return (
      <Container maxWidth="lg">
        <Box sx={{ display: 'flex', justifyContent: 'center', my: 4 }}>
          <CircularProgress />
        </Box>
      </Container>
    );
  }

  if (error) {
    return (
      <Container maxWidth="lg">
        <Alert severity="error" sx={{ mt: 3 }}>
          {error}
        </Alert>
      </Container>
    );
  }

  if (!analysis) {
    return (
      <Container maxWidth="lg">
        <Alert severity="warning" sx={{ mt: 3 }}>
          Analysis not found.
        </Alert>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Paper elevation={3} sx={{ p: 3, mt: 3 }}>
        <Typography variant="h4" gutterBottom align="center" color="primary">
          Analysis Report
        </Typography>

        <Box sx={{ mb: 3 }}>
          <Typography variant="h6" gutterBottom>
            Document Information
          </Typography>
          <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: 2, mb: 3 }}>
            <Box>
              <Typography variant="body1"><strong>Document Name:</strong> {analysis.documentName}</Typography>
            </Box>
            <Box>
              <Typography variant="body1"><strong>Document Type:</strong> {analysis.documentType.toUpperCase()}</Typography>
            </Box>
            <Box>
              <Typography variant="body1"><strong>Document Size:</strong> {(analysis.documentSize / 1024).toFixed(2)} KB</Typography>
            </Box>
            <Box>
              <Typography variant="body1"><strong>Analysis Date:</strong> {analysis.createdAt ? new Date(analysis.createdAt).toLocaleString() : 'N/A'}</Typography>
            </Box>
          </Box>
        </Box>

        <Box sx={{ mb: 3 }}>
          <Typography variant="h6" gutterBottom>
            Plagiarism Summary
          </Typography>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2 }}>
            <Box sx={{ width: '100%', mr: 1 }}>
              <LinearProgress 
                variant="determinate" 
                value={Math.min(100, analysis.plagiarismPercentage || 0)} 
                sx={{ 
                  height: 20, 
                  borderRadius: 1,
                  backgroundColor: getPlagiarismColor(getPlagiarismLevel(analysis.plagiarismPercentage))
                }}
              />
            </Box>
            <Typography variant="h5" color="secondary">
              {analysis.plagiarismPercentage !== undefined ? `${analysis.plagiarismPercentage.toFixed(2)}%` : 'N/A'}
            </Typography>
            <Chip
              label={getPlagiarismLevel(analysis.plagiarismPercentage)}
              sx={{ 
                backgroundColor: getPlagiarismColor(getPlagiarismLevel(analysis.plagiarismPercentage)),
                color: 'white',
                fontWeight: 'bold'
              }}
            />
          </Box>
        </Box>

        {analysis.analysisResult && (
          <Box sx={{ mb: 3 }}>
            <Typography variant="h6" gutterBottom>
              Analysis Report
            </Typography>
            <Paper variant="outlined" sx={{ p: 2, whiteSpace: 'pre-wrap', fontFamily: 'monospace', maxHeight: 300, overflowY: 'auto' }}>
              {analysis.analysisResult}
            </Paper>
          </Box>
        )}

        {analysis.plagiarismMatches && analysis.plagiarismMatches.length > 0 && (
          <Box>
            <Typography variant="h6" gutterBottom>
              Detected Plagiarism Matches ({analysis.plagiarismMatches.length})
            </Typography>
            {analysis.plagiarismMatches.map((match, index) => (
              <Accordion key={match.id || index}>
                <AccordionSummary
                  expandIcon={<ExpandMoreIcon />}
                  sx={{ 
                    backgroundColor: 'rgba(255, 0, 0, 0.05)',
                    '&:hover': { backgroundColor: 'rgba(255, 0, 0, 0.1)' }
                  }}
                >
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, width: '100%' }}>
                    <Chip 
                      label={`Match ${index + 1}`} 
                      size="small" 
                      sx={{ 
                        backgroundColor: getPlagiarismColor(getPlagiarismLevel(match.similarity / 100 * 100)), 
                        color: 'white',
                        fontWeight: 'bold'
                      }} 
                    />
                    <Typography variant="subtitle2">
                      Similarity: {match.similarity ? match.similarity.toFixed(2) : 'N/A'}%
                    </Typography>
                    <Typography variant="body2" color="textSecondary">
                      {match.sourceTitle}
                    </Typography>
                  </Box>
                </AccordionSummary>
                <AccordionDetails>
                  <TableContainer>
                    <Table size="small">
                      <TableBody>
                        <TableRow>
                          <TableCell><strong>Source URL:</strong></TableCell>
                          <TableCell>
                            <a href={match.sourceUrl} target="_blank" rel="noopener noreferrer">
                              {match.sourceUrl}
                            </a>
                          </TableCell>
                        </TableRow>
                        <TableRow>
                          <TableCell><strong>Matched Text:</strong></TableCell>
                          <TableCell>
                            <Box sx={{ 
                              p: 1, 
                              backgroundColor: 'rgba(255, 0, 0, 0.1)', 
                              borderLeft: '3px solid #f44336',
                              fontFamily: 'monospace',
                              wordWrap: 'break-word'
                            }}>
                              {match.matchedText}
                            </Box>
                          </TableCell>
                        </TableRow>
                        <TableRow>
                          <TableCell><strong>Original Text:</strong></TableCell>
                          <TableCell>
                            <Box sx={{ 
                              p: 1, 
                              backgroundColor: 'rgba(0, 255, 0, 0.1)', 
                              borderLeft: '3px solid #4caf50',
                              fontFamily: 'monospace',
                              wordWrap: 'break-word'
                            }}>
                              {match.originalText}
                            </Box>
                          </TableCell>
                        </TableRow>
                        <TableRow>
                          <TableCell><strong>Positions:</strong></TableCell>
                          <TableCell>
                            Start: {match.startPosition}, End: {match.endPosition}
                          </TableCell>
                        </TableRow>
                      </TableBody>
                    </Table>
                  </TableContainer>
                </AccordionDetails>
              </Accordion>
            ))}
          </Box>
        )}

        {(!analysis.plagiarismMatches || analysis.plagiarismMatches.length === 0) && (
          <Alert severity="success">
            No significant matches found. The document appears to be original.
          </Alert>
        )}
      </Paper>
    </Container>
  );
};

export default AnalysisDetail;