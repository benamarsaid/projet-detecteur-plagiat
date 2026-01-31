import React from 'react';
import { AppBar, Toolbar, Typography, Button, Box } from '@mui/material';
import { Link } from 'react-router-dom';

const Header = ({ currentUser, setCurrentUser }) => {
  const handleLogout = () => {
    localStorage.removeItem('currentUser');
    setCurrentUser(null);
  };

  return (
    <AppBar position="static" sx={{ marginBottom: 3 }}>
      <Toolbar>
        <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
          <Link to="/" style={{ textDecoration: 'none', color: 'inherit' }}>
            Plagiarism Detector
          </Link>
        </Typography>
        <Box>
          {currentUser ? (
            <>
              <Typography variant="body1" component="span" sx={{ mr: 2 }}>
                Welcome, {currentUser.username}
              </Typography>
              <Button color="inherit" component={Link} to="/history" sx={{ mr: 1 }}>
                History
              </Button>
              <Button color="inherit" onClick={handleLogout}>
                Logout
              </Button>
            </>
          ) : (
            <>
              <Button color="inherit" component={Link} to="/" sx={{ mr: 1 }}>
                Home
              </Button>
              {!currentUser && (
                <Button color="inherit" component={Link} to="/login" sx={{ mr: 1 }}>
                  Login
                </Button>
              )}
              <Button color="inherit" component={Link} to="/history" sx={{ mr: 1 }}>
                History
              </Button>
            </>
          )}
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Header;