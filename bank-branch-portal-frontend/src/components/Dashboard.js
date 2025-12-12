import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './Dashboard.css';

const Dashboard = () => {
  const navigate = useNavigate();
  const [stats, setStats] = useState({
    activeCustomers: 0,
    activeAccounts: 0,
    totalBalance: 0,
    activeLoans: 0,
    totalLoanAmount: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchStats();
  }, []);

  const handleCreateCustomer = () => {
    navigate('/customers');
  };

  const handleOpenAccount = () => {
    navigate('/accounts');
  };

  const handleProcessTransaction = () => {
    navigate('/transactions');
  };

  const handleViewReports = () => {
    navigate('/reports');
  };

  const fetchStats = async () => {
    console.log('Authorization header:', axios.defaults.headers.common['Authorization']);
    console.log('Token from localStorage:', localStorage.getItem('token'));
    console.log('Axios baseURL:', axios.defaults.baseURL);
    console.log('Making requests to stats endpoints');
    try {
      const [customerStats, accountStats, balanceStats, loanStats, loanAmountStats] = await Promise.all([
        axios.get('/api/v1/customers/stats/active-count'),
        axios.get('/api/v1/accounts/stats/active-count'),
        axios.get('/api/v1/accounts/stats/total-balance'),
        axios.get('/api/v1/loans/stats/active-count'),
        axios.get('/api/v1/loans/stats/total-amount')
      ]);

      console.log('Stats fetched successfully:', {
        activeCustomers: customerStats.data,
        activeAccounts: accountStats.data,
        totalBalance: balanceStats.data,
        activeLoans: loanStats.data,
        totalLoanAmount: loanAmountStats.data
      });

      setStats({
        activeCustomers: customerStats.data || 0,
        activeAccounts: accountStats.data || 0,
        totalBalance: balanceStats.data || 0,
        activeLoans: loanStats.data || 0,
        totalLoanAmount: loanAmountStats.data || 0
      });
    } catch (error) {
      console.error('Error fetching stats:', error);
      console.error('Error response:', error.response);
      console.error('Error status:', error.response?.status);
      console.error('Error data:', error.response?.data);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading dashboard...</div>;
  }

  return (
    <div className="dashboard">
      <h1>State Bank of India - Branch Dashboard</h1>

      <div className="stats-grid">
        <div className="stat-card">
          <h3>Active Customers</h3>
          <div className="stat-number">{stats.activeCustomers}</div>
        </div>

        <div className="stat-card">
          <h3>Active Accounts</h3>
          <div className="stat-number">{stats.activeAccounts}</div>
        </div>

        <div className="stat-card">
          <h3>Total Deposits</h3>
          <div className="stat-number">₹{stats.totalBalance.toLocaleString()}</div>
        </div>

        <div className="stat-card">
          <h3>Active Loans</h3>
          <div className="stat-number">{stats.activeLoans}</div>
        </div>

        <div className="stat-card">
          <h3>Total Loan Amount</h3>
          <div className="stat-number">₹{stats.totalLoanAmount.toLocaleString()}</div>
        </div>
      </div>

      <div className="quick-actions">
        <h2>Quick Actions</h2>
        <div className="action-buttons">
          <button className="action-btn" onClick={handleCreateCustomer}>Create Customer</button>
          <button className="action-btn" onClick={handleOpenAccount}>Open Account</button>
          <button className="action-btn" onClick={handleProcessTransaction}>Process Transaction</button>
          <button className="action-btn" onClick={handleViewReports}>View Reports</button>
        </div>
      </div>

      <div className="recent-activity">
        <h2>Recent Activity</h2>
        <div className="activity-list">
          <div className="activity-item">
            <span className="activity-time">2 hours ago</span>
            <span className="activity-desc">New customer onboarded</span>
          </div>
          <div className="activity-item">
            <span className="activity-time">4 hours ago</span>
            <span className="activity-desc">Account opened for customer #12345</span>
          </div>
          <div className="activity-item">
            <span className="activity-time">6 hours ago</span>
            <span className="activity-desc">Transaction processed: ₹50,000</span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;