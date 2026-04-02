import { InputHTMLAttributes, ReactNode } from 'react';

type Props = InputHTMLAttributes<HTMLInputElement> & {
  label: string;
  hint?: ReactNode;
  error?: string;
};

export function TextInput({ label, hint, error, className = '', ...props }: Props) {
  const inputClasses = error 
    ? `mt-1 block w-full rounded-md border-red-300 shadow-sm focus:border-red-500 focus:ring-red-500 ${className}`
    : `mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 ${className}`;

  return (
    <label className="block">
      <span className="block text-sm font-medium text-gray-700">{label}</span>
      <input
        className={inputClasses}
        {...props}
      />
      {error && <div className="text-xs text-red-600 mt-1">{error}</div>}
      {hint && !error && <div className="text-xs text-gray-500 mt-1">{hint}</div>}
    </label>
  );
}


