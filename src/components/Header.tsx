import { Link, NavLink, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { UserDropdown } from './UserDropdown';

export function Header() {
  const { isAuthenticated, isLoading } = useAuth();
  const location = useLocation();
  const linkBase = 'px-3 py-2 rounded-md text-sm font-medium';

  // Define pages where navigation links should be hidden
  const hideNavigationPages = ['/login', '/signup', '/forgot-password'];
  const shouldHideNavigation = hideNavigationPages.includes(location.pathname);

  return (
    <header className="bg-white border-b">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex h-16 items-center justify-between">
          <Link to="/" className="text-xl font-bold text-blue-700">TARDUS</Link>
          <nav className="flex items-center space-x-1">
            {/* Only show navigation links when not on auth pages */}
            {!shouldHideNavigation && (
              <>
                <NavLink to="/" end className={({ isActive }) => `${linkBase} ${isActive ? 'bg-blue-100 text-blue-800' : 'text-gray-700 hover:bg-gray-100'}`}>Home</NavLink>
                <NavLink to="/job-application" className={({ isActive }) => `${linkBase} ${isActive ? 'bg-blue-100 text-blue-800' : 'text-gray-700 hover:bg-gray-100'}`}>Careers</NavLink>
                <NavLink to="/event" className={({ isActive }) => `${linkBase} ${isActive ? 'bg-blue-100 text-blue-800' : 'text-gray-700 hover:bg-gray-100'}`}>Events</NavLink>
              </>
            )}
            
            {isLoading ? (
              <div className="w-8 h-8 border-2 border-blue-600 border-t-transparent rounded-full animate-spin"></div>
            ) : isAuthenticated ? (
              <UserDropdown />
            ) : (
              <>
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
              </>
            )}
          </nav>
        </div>
      </div>
    </header>
  );
}