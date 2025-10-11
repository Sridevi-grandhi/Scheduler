import { Link, NavLink } from 'react-router-dom';

export function Header() {
  const linkBase = 'px-3 py-2 rounded-md text-sm font-medium';
  return (
    <header className="bg-white border-b">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex h-16 items-center justify-between">
          <Link to="/" className="text-xl font-bold text-blue-700">TARDUS</Link>
          <nav className="flex items-center space-x-1">
            <NavLink to="/" end className={({ isActive }) => `${linkBase} ${isActive ? 'bg-blue-100 text-blue-800' : 'text-gray-700 hover:bg-gray-100'}`}>Home</NavLink>
            <NavLink to="/job-application" className={({ isActive }) => `${linkBase} ${isActive ? 'bg-blue-100 text-blue-800' : 'text-gray-700 hover:bg-gray-100'}`}>Careers</NavLink>
            <NavLink to="/event" className={({ isActive }) => `${linkBase} ${isActive ? 'bg-blue-100 text-blue-800' : 'text-gray-700 hover:bg-gray-100'}`}>Events</NavLink>
            <Link 
              to="/signup" 
              className="px-3 py-2 rounded-md text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 transition-colors"
              title="Click here to create your TARDUS account."
            >
              Sign Up
            </Link>
            <Link 
              to="/login" 
              className="px-3 py-2 rounded-md text-sm font-medium text-blue-600 border border-blue-600 hover:bg-blue-50 transition-colors"
              title="Click here to access your TARDUS account."
            >
              Login
            </Link>
          </nav>
        </div>
      </div>
    </header>
  );
}


