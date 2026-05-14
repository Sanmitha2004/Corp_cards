import React from 'react';
import { Outlet, useLocation, Link } from 'react-router-dom';
import Sidebar from './Sidebar';
import { useAuth } from '../../context/AuthContext';
import { notifApi } from '../../api';
import { useEffect, useState } from 'react';

const PAGE_TITLES = {
  '/dashboard': 'Dashboard',
  '/notifications': 'Notifications',
  '/cards/my': 'My Cards',
  '/cards/requests': 'Card Requests',
  '/transactions': 'Transactions',
  '/expenses/lines': 'Expense Lines',
  '/expenses/reports': 'Expense Reports',
  '/expenses/approvals': 'Approvals Queue',
  '/organizations': 'Organizations',
  '/programs': 'Programs',
  '/controls': 'Card Controls',
  '/statements': 'Statements',
  '/disputes': 'Disputes',
  '/exports': 'Exports',
  '/compliance/rules': 'Policy Rules',
  '/compliance/breaches': 'Breaches',
  '/analytics': 'Analytics',
};

export default function AppLayout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [unread, setUnread] = useState(0);

  const title = PAGE_TITLES[location.pathname] ?? 'CorpCards';
  const initials = user?.name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0,2) ?? 'U';

  useEffect(() => {
    if (!user) return;
    const fetch = () => notifApi.getCount().then(r => setUnread(r.data.data?.count ?? 0)).catch(() => {});
    fetch();
    const interval = setInterval(fetch, 30000);
    return () => clearInterval(interval);
  }, [user]);

  return (
    <div className="cc-app">
      <Sidebar />
      <div className="cc-main">
        <header className="cc-header">
          <span className="cc-header-title">{title}</span>
          <div className="cc-header-actions">
            <Link to="/notifications" className="cc-notif-btn" title="Notifications">
              🔔
              {unread > 0 && <span className="cc-notif-badge">{unread > 99 ? '99+' : unread}</span>}
            </Link>
            <div className="cc-avatar" title={user?.name}>{initials}</div>
            <button onClick={logout} className="cc-btn cc-btn-ghost cc-btn-sm" style={{ color: 'var(--cc-text-muted)', fontSize: '0.8rem' }}>
              Logout
            </button>
          </div>
        </header>
        <div className="cc-content">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
