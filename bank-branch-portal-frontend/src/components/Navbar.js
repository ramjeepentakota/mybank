import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Navbar.css';

const Navbar = ({ user, onLogout }) => {
  const navigate = useNavigate();

  const handleLogout = () => {
    onLogout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <h3>State Bank of India - Branch Portal</h3>
      </div>

      <div className="navbar-menu">
        <Link to="/dashboard" className="nav-link">Dashboard</Link>
        <Link to="/customers" className="nav-link">Customer Management</Link>
        <Link to="/accounts" className="nav-link">Account Management</Link>
        <Link to="/loans" className="nav-link">Loan Management</Link>
        <Link to="/transactions" className="nav-link">Transaction Processing</Link>
        <Link to="/reports" className="nav-link">Reports</Link>
      </div>

      <div className="navbar-user">
        <span className="user-info">Welcome, {user?.username}</span>
        <button onClick={handleLogout} className="logout-btn">Logout</button>
      </div>
    </nav>
  );
};

export default Navbar;