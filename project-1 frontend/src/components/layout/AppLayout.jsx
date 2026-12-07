import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { RoleBadge } from '../ui/Badges';

const NAV = {
  ADMIN: [
    { to: '/teacher', label: 'Dashboard' },
    { to: '/courses', label: 'Courses' },
    { to: '/admin/users', label: 'Users' },
  ],
  TEACHER: [
    { to: '/teacher', label: 'Dashboard' },
    { to: '/courses', label: 'My courses' },
  ],
  STUDENT: [
    { to: '/student', label: 'Dashboard' },
    { to: '/my-courses', label: 'My courses' },
  ],
};

export function BrandMark() {
  return (
    <span className="brand-mark" aria-hidden="true">
      <svg width="18" height="18" viewBox="0 0 32 32">
        <path d="M6 22l6-7 5 5 9-11" stroke="white" strokeWidth="3.5" fill="none" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    </span>
  );
}

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [open, setOpen] = useState(false);

  useEffect(() => setOpen(false), [location.pathname]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app">
      <aside className={`sidebar ${open ? 'open' : ''}`} aria-label="Main navigation">
        <div className="brand">
          <BrandMark /> OutcomeTrack
        </div>
        <nav className="nav">
          {(NAV[user.role] || []).map((item) => (
            <NavLink key={item.to} to={item.to} end={item.to === '/teacher' || item.to === '/student'}>
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div style={{ fontWeight: 600 }}>{user.fullName}</div>
          <div className="muted small" style={{ marginBottom: 8, overflowWrap: 'anywhere' }}>
            {user.email}
          </div>
          <div className="btn-row" style={{ alignItems: 'center', justifyContent: 'space-between' }}>
            <RoleBadge role={user.role} />
            <button type="button" className="btn btn-sm" onClick={handleLogout}>
              Log out
            </button>
          </div>
        </div>
      </aside>
      <div className={`backdrop ${open ? 'open' : ''}`} onClick={() => setOpen(false)} />

      <div className="main">
        <header className="topbar">
          <button type="button" className="icon-btn" onClick={() => setOpen(true)} aria-label="Open menu">
            ☰
          </button>
          <div className="brand" style={{ padding: 0 }}>
            <BrandMark /> OutcomeTrack
          </div>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
