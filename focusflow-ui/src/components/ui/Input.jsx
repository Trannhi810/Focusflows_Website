import React, { forwardRef } from 'react';

const Input = forwardRef(({ 
  label, 
  error, 
  leftIcon, 
  rightIcon, 
  className = '', 
  fullWidth = true,
  ...props 
}, ref) => {
  return (
    <div className={`${fullWidth ? 'w-full' : ''} ${className}`}>
      {label && (
        <label className="block text-sm font-semibold text-slate-700 mb-1.5 ml-1">
          {label}
        </label>
      )}
      
      <div className="relative">
        {leftIcon && (
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400">
            {leftIcon}
          </div>
        )}
        
        <input
          ref={ref}
          className={`
            block w-full rounded-xl border text-sm transition-all duration-200
            ${error 
              ? 'border-red-300 text-red-900 focus:ring-red-500 focus:border-red-500 placeholder-red-300' 
              : 'border-slate-200 text-slate-900 focus:ring-primary-500 focus:border-primary-500 placeholder-slate-400 hover:border-slate-300'
            }
            ${leftIcon ? 'pl-10' : 'pl-4'}
            ${rightIcon ? 'pr-10' : 'pr-4'}
            py-2.5 bg-white shadow-sm focus:outline-none focus:ring-2 focus:ring-opacity-20
          `}
          {...props}
        />
        
        {rightIcon && (
          <div className="absolute inset-y-0 right-0 pr-3 flex items-center text-slate-400">
            {rightIcon}
          </div>
        )}
      </div>

      {error && (
        <p className="mt-1.5 text-xs text-red-500 ml-1 font-medium">{error}</p>
      )}
    </div>
  );
});

Input.displayName = 'Input';

export default Input;
