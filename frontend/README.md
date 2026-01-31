# Plagiarism Detection System - Frontend

A professional React frontend for the plagiarism detection system built with Material-UI components and responsive design.

## Features

- **Modern UI/UX**: Clean, professional interface built with Material-UI
- **Document Upload**: Support for PDF, DOC, DOCX, and TXT files
- **Real-time Analysis**: Instant plagiarism detection and reporting
- **Analysis History**: Track and review all previous analyses
- **Detailed Reports**: Comprehensive plagiarism reports with matched sources
- **User Authentication**: Secure login and registration system
- **Responsive Design**: Works on desktop, tablet, and mobile devices

## Technology Stack

- **Frontend**: React 19 with Vite
- **Styling**: Material-UI (MUI) for professional components
- **Routing**: React Router DOM for navigation
- **HTTP Client**: Axios with interceptors for API calls
- **Icons**: Material Icons

## Installation

1. Ensure you have Node.js installed on your machine
2. Install dependencies:
   ```bash
   npm install
   ```

## Running the Application

1. Make sure the backend server is running on `http://localhost:8080`
2. Start the frontend development server:
   ```bash
   npm run dev
   ```
3. Open your browser and navigate to `http://localhost:5173`

## API Integration

The frontend connects to the backend API at `http://localhost:8080/api` and uses the following endpoints:

- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User authentication
- `POST /api/analyses/analyze` - Document analysis
- `GET /api/analyses/user/{userId}` - User's analysis history
- `GET /api/analyses/{id}` - Specific analysis details

## Components Structure

- `App.jsx` - Main application component with routing
- `Header.jsx` - Navigation bar with user controls
- `HomePage.jsx` - Main page for document upload and analysis
- `AnalysisHistory.jsx` - Page showing user's analysis history
- `AnalysisDetail.jsx` - Detailed view of a specific analysis
- `LoginRegister.jsx` - Authentication component
- `api/api.js` - Centralized API calls with interceptors

## Key Features

### Plagiarism Score Visualization
- Color-coded scores indicating risk levels
- Progress bars for intuitive understanding
- Detailed breakdown of matched content

### Document Analysis
- File type and size validation
- Real-time processing feedback
- Comprehensive analysis reports

### User Management
- Registration and login system
- Personal analysis history
- Session persistence

## Responsive Design

The application is designed to work seamlessly across different device sizes:
- Desktop: Full feature set with side panels
- Tablet: Optimized layout for medium screens
- Mobile: Touch-friendly interface with collapsible elements

## Security

- Authentication interceptors
- Protected routes
- Secure session handling

## Development

For development, run:
```bash
npm run dev
```

For production build:
```bash
npm run build
```

Linting:
```bash
npm run lint
```
