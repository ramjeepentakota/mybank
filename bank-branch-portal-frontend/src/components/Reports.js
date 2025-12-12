import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Reports.css';

const Reports = () => {
  const [stats, setStats] = useState({
    totalCustomers: 0,
    activeCustomers: 0,
    totalAccounts: 0,
    activeAccounts: 0,
    totalBalance: 0,
    totalLoans: 0,
    activeLoans: 0,
    totalLoanAmount: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      const [
        customersRes,
        accountsRes,
        loansRes
      ] = await Promise.all([
        axios.get('/api/v1/customers/stats/active-count'),
        axios.get('/api/v1/accounts/stats/active-count'),
        axios.get('/api/v1/loans/stats/active-count')
      ]);

      const totalBalanceRes = await axios.get('/api/v1/accounts/stats/total-balance');
      const totalLoanAmountRes = await axios.get('/api/v1/loans/stats/total-amount');

      setStats({
        totalCustomers: customersRes.data || 0,
        activeCustomers: customersRes.data || 0,
        totalAccounts: accountsRes.data || 0,
        activeAccounts: accountsRes.data || 0,
        totalBalance: totalBalanceRes.data || 0,
        totalLoans: loansRes.data || 0,
        activeLoans: loansRes.data || 0,
        totalLoanAmount: totalLoanAmountRes.data || 0
      });
    } catch (error) {
      console.error('Error fetching stats:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading reports...</div>;
  }

  return (
    <div className="reports-page">
      <div className="page-header">
        <h1>Reports & Analytics</h1>
        <button className="btn-primary" onClick={fetchStats}>
          Refresh Data
        </button>
      </div>

      <div className="reports-grid">
        <div className="report-section">
          <h2>Customer Statistics</h2>
          <div className="stats-cards">
            <div className="stat-card">
              <h3>Total Customers</h3>
              <div className="stat-value">{stats.totalCustomers}</div>
            </div>
            <div className="stat-card">
              <h3>Active Customers</h3>
              <div className="stat-value">{stats.activeCustomers}</div>
            </div>
          </div>
        </div>

        <div className="report-section">
          <h2>Account Statistics</h2>
          <div className="stats-cards">
            <div className="stat-card">
              <h3>Total Accounts</h3>
              <div className="stat-value">{stats.totalAccounts}</div>
            </div>
            <div className="stat-card">
              <h3>Active Accounts</h3>
              <div className="stat-value">{stats.activeAccounts}</div>
            </div>
            <div className="stat-card">
              <h3>Total Balance</h3>
              <div className="stat-value">₹{stats.totalBalance.toLocaleString()}</div>
            </div>
          </div>
        </div>

        <div className="report-section">
          <h2>Loan Statistics</h2>
          <div className="stats-cards">
            <div className="stat-card">
              <h3>Total Loans</h3>
              <div className="stat-value">{stats.totalLoans}</div>
            </div>
            <div className="stat-card">
              <h3>Active Loans</h3>
              <div className="stat-value">{stats.activeLoans}</div>
            </div>
            <div className="stat-card">
              <h3>Total Loan Amount</h3>
              <div className="stat-value">₹{stats.totalLoanAmount.toLocaleString()}</div>
            </div>
          </div>
        </div>

        <div className="report-section">
          <h2>Financial Overview</h2>
          <div className="overview-chart">
            <div className="chart-item">
              <span className="label">Assets (Deposits)</span>
              <span className="value">₹{stats.totalBalance.toLocaleString()}</span>
            </div>
            <div className="chart-item">
              <span className="label">Liabilities (Loans)</span>
              <span className="value">₹{stats.totalLoanAmount.toLocaleString()}</span>
            </div>
            <div className="chart-item total">
              <span className="label">Net Position</span>
              <span className="value">₹{(stats.totalBalance - stats.totalLoanAmount).toLocaleString()}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Reports;