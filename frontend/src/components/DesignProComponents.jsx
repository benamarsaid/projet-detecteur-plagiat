import React from 'react';

// Design Pro - Professional Component Library

// Primary Button Component
export const Button = ({ 
  children, 
  variant = 'primary', 
  size = 'md', 
  disabled = false, 
  loading = false, 
  className = '', 
  ...props 
}) => {
  const baseClasses = 'btn transition-all-fast focus-ring';
  
  const variantClasses = {
    primary: 'btn-primary',
    secondary: 'btn-secondary',
    outline: 'btn-outline',
    ghost: 'btn-ghost'
  };
  
  const sizeClasses = {
    sm: 'btn-sm',
    md: '',
    lg: 'btn-lg'
  };
  
  const disabledClasses = disabled ? 'opacity-50 cursor-not-allowed' : '';
  const loadingClasses = loading ? 'opacity-75' : '';
  
  const classes = `${baseClasses} ${variantClasses[variant]} ${sizeClasses[size]} ${disabledClasses} ${loadingClasses} ${className}`;
  
  return (
    <button 
      className={classes} 
      disabled={disabled || loading} 
      {...props}
    >
      {loading && (
        <svg className="animate-spin -ml-1 mr-2 h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
          <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
          <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
        </svg>
      )}
      {children}
    </button>
  );
};

// Card Component
export const Card = ({ 
  children, 
  className = '', 
  hover = true, 
  ...props 
}) => {
  const baseClasses = 'card';
  const hoverClasses = hover ? 'hover:scale-105 hover:shadow-lg' : '';
  const classes = `${baseClasses} ${hoverClasses} ${className}`;
  
  return (
    <div className={classes} {...props}>
      {children}
    </div>
  );
};

// Card Header Component
export const CardHeader = ({ 
  children, 
  className = '', 
  ...props 
}) => {
  const classes = `card-header ${className}`;
  
  return (
    <div className={classes} {...props}>
      {children}
    </div>
  );
};

// Card Body Component
export const CardBody = ({ 
  children, 
  className = '', 
  ...props 
}) => {
  const classes = `card-body ${className}`;
  
  return (
    <div className={classes} {...props}>
      {children}
    </div>
  );
};

// Card Footer Component
export const CardFooter = ({ 
  children, 
  className = '', 
  ...props 
}) => {
  const classes = `card-footer ${className}`;
  
  return (
    <div className={classes} {...props}>
      {children}
    </div>
  );
};

// Input Component
export const Input = ({ 
  label, 
  error, 
  helperText, 
  className = '', 
  ...props 
}) => {
  return (
    <div className="mb-4">
      {label && (
        <label className="block text-sm font-medium text-gray-700 mb-1">
          {label}
        </label>
      )}
      <input 
        className={`input-field ${error ? 'border-error-500 focus:ring-error-500' : ''} ${className}`}
        {...props}
      />
      {error && (
        <p className="mt-1 text-sm text-error-600">{error}</p>
      )}
      {helperText && !error && (
        <p className="mt-1 text-sm text-gray-500">{helperText}</p>
      )}
    </div>
  );
};

// Select Component
export const Select = ({ 
  label, 
  error, 
  helperText, 
  options = [], 
  className = '', 
  ...props 
}) => {
  return (
    <div className="mb-4">
      {label && (
        <label className="block text-sm font-medium text-gray-700 mb-1">
          {label}
        </label>
      )}
      <select 
        className={`select-field ${error ? 'border-error-500 focus:ring-error-500' : ''} ${className}`}
        {...props}
      >
        {options.map((option, index) => (
          <option key={index} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
      {error && (
        <p className="mt-1 text-sm text-error-600">{error}</p>
      )}
      {helperText && !error && (
        <p className="mt-1 text-sm text-gray-500">{helperText}</p>
      )}
    </div>
  );
};

// Textarea Component
export const Textarea = ({ 
  label, 
  error, 
  helperText, 
  className = '', 
  ...props 
}) => {
  return (
    <div className="mb-4">
      {label && (
        <label className="block text-sm font-medium text-gray-700 mb-1">
          {label}
        </label>
      )}
      <textarea 
        className={`input-field ${error ? 'border-error-500 focus:ring-error-500' : ''} ${className}`}
        rows="4"
        {...props}
      />
      {error && (
        <p className="mt-1 text-sm text-error-600">{error}</p>
      )}
      {helperText && !error && (
        <p className="mt-1 text-sm text-gray-500">{helperText}</p>
      )}
    </div>
  );
};

// Alert Component
export const Alert = ({ 
  children, 
  type = 'info', 
  className = '', 
  dismissible = false, 
  onDismiss,
  ...props 
}) => {
  const baseClasses = 'alert';
  
  const typeClasses = {
    info: 'alert-info',
    success: 'alert-success',
    warning: 'alert-warning',
    error: 'alert-error'
  };
  
  const classes = `${baseClasses} ${typeClasses[type]} ${className}`;
  
  return (
    <div className={classes} {...props}>
      <div className="flex-1">{children}</div>
      {dismissible && (
        <button 
          onClick={onDismiss}
          className="ml-4 text-current opacity-70 hover:opacity-100 focus:outline-none"
        >
          <svg className="h-5 w-5" fill="currentColor" viewBox="0 0 20 20">
            <path fillRule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clipRule="evenodd" />
          </svg>
        </button>
      )}
    </div>
  );
};

// Badge Component
export const Badge = ({ 
  children, 
  variant = 'primary', 
  className = '', 
  ...props 
}) => {
  const baseClasses = 'badge';
  
  const variantClasses = {
    primary: 'badge-primary',
    success: 'badge-success',
    warning: 'badge-warning',
    error: 'badge-error'
  };
  
  const classes = `${baseClasses} ${variantClasses[variant]} ${className}`;
  
  return (
    <span className={classes} {...props}>
      {children}
    </span>
  );
};

// Progress Bar Component
export const ProgressBar = ({ 
  value, 
  max = 100, 
  className = '', 
  showPercentage = false,
  ...props 
}) => {
  const percentage = Math.min(100, Math.max(0, (value / max) * 100));
  
  return (
    <div className={`progress-container ${className}`} {...props}>
      <div 
        className="progress-bar" 
        style={{ width: `${percentage}%` }}
      />
      {showPercentage && (
        <span className="text-xs text-gray-600 mt-1 block text-center">
          {percentage.toFixed(0)}%
        </span>
      )}
    </div>
  );
};

// Skeleton Loader Component
export const Skeleton = ({ 
  className = '', 
  width = '100%', 
  height = '1rem',
  ...props 
}) => {
  return (
    <div 
      className={`skeleton ${className}`}
      style={{ width, height }}
      {...props}
    />
  );
};

// Modal Component
export const Modal = ({ 
  isOpen, 
  onClose, 
  title, 
  children, 
  size = 'md',
  ...props 
}) => {
  if (!isOpen) return null;
  
  const sizeClasses = {
    sm: 'max-w-md',
    md: 'max-w-xl',
    lg: 'max-w-3xl',
    xl: 'max-w-5xl'
  };
  
  return (
    <div className="fixed inset-0 z-modal overflow-y-auto" {...props}>
      <div className="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <div className="fixed inset-0 bg-black bg-opacity-50 transition-opacity" onClick={onClose}></div>
        <span className="hidden sm:inline-block sm:align-middle sm:h-screen">&#8203;</span>
        <div className={`inline-block align-bottom bg-white rounded-2xl text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:w-full ${sizeClasses[size]}`}>
          {title && (
            <div className="card-header border-b">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-medium text-gray-900">{title}</h3>
                <button 
                  onClick={onClose}
                  className="text-gray-400 hover:text-gray-600 focus:outline-none"
                >
                  <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>
            </div>
          )}
          <div className="card-body">
            {children}
          </div>
        </div>
      </div>
    </div>
  );
};

// Tooltip Component
export const Tooltip = ({ 
  children, 
  content, 
  position = 'top',
  ...props 
}) => {
  const positionClasses = {
    top: 'bottom-full left-1/2 transform -translate-x-1/2 mb-2',
    bottom: 'top-full left-1/2 transform -translate-x-1/2 mt-2',
    left: 'right-full top-1/2 transform -translate-y-1/2 mr-2',
    right: 'left-full top-1/2 transform -translate-y-1/2 ml-2'
  };
  
  return (
    <div className="relative group inline-block" {...props}>
      {children}
      <div className={`absolute z-tooltip invisible group-hover:visible opacity-0 group-hover:opacity-100 transition-all duration-200 bg-gray-900 text-white text-xs rounded-lg py-1 px-2 whitespace-nowrap ${positionClasses[position]}`}>
        {content}
        <div className={`absolute w-2 h-2 bg-gray-900 transform rotate-45 ${position === 'top' ? 'top-full left-1/2 -translate-x-1/2 -mt-1' : position === 'bottom' ? 'bottom-full left-1/2 -translate-x-1/2 -mb-1' : position === 'left' ? 'left-full top-1/2 -translate-y-1/2 -ml-1' : 'right-full top-1/2 -translate-y-1/2 -mr-1'}`}></div>
      </div>
    </div>
  );
};

// Divider Component
export const Divider = ({ 
  children, 
  className = '', 
  ...props 
}) => {
  return (
    <div className={`flex items-center my-4 ${className}`} {...props}>
      <div className="flex-grow border-t border-gray-300"></div>
      {children && (
        <span className="flex-shrink mx-4 text-gray-500 text-sm">{children}</span>
      )}
      <div className="flex-grow border-t border-gray-300"></div>
    </div>
  );
};

// Avatar Component
export const Avatar = ({ 
  src, 
  alt, 
  size = 'md', 
  className = '', 
  fallback = '?',
  ...props 
}) => {
  const sizeClasses = {
    sm: 'w-8 h-8',
    md: 'w-10 h-10',
    lg: 'w-12 h-12',
    xl: 'w-16 h-16'
  };
  
  const classes = `rounded-full object-cover ${sizeClasses[size]} ${className}`;
  
  return (
    <div className={`relative inline-block ${sizeClasses[size]}`} {...props}>
      {src ? (
        <img src={src} alt={alt} className={classes} />
      ) : (
        <div className={`${classes} bg-gray-200 flex items-center justify-center text-gray-600 font-medium`}>
          {fallback}
        </div>
      )}
    </div>
  );
};

// Icon Component
export const Icon = ({ 
  name, 
  size = 'md', 
  className = '', 
  ...props 
}) => {
  const sizeClasses = {
    sm: 'w-4 h-4',
    md: 'w-5 h-5',
    lg: 'w-6 h-6',
    xl: 'w-8 h-8'
  };
  
  // This is a simplified version - in a real app you'd use a proper icon library
  return (
    <svg 
      className={`${sizeClasses[size]} ${className}`} 
      fill="currentColor" 
      viewBox="0 0 20 20"
      {...props}
    >
      {/* Placeholder - replace with actual icon paths */}
      <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM9.555 7.168A1 1 0 008 8v4a1 1 0 001.555.832l3-2a1 1 0 000-1.664l-3-2z" clipRule="evenodd" />
    </svg>
  );
};

export default {
  Button,
  Card,
  CardHeader,
  CardBody,
  CardFooter,
  Input,
  Select,
  Textarea,
  Alert,
  Badge,
  ProgressBar,
  Skeleton,
  Modal,
  Tooltip,
  Divider,
  Avatar,
  Icon
};