import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Accounts.css';

const Accounts = () => {
  const [accounts, setAccounts] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingAccount, setEditingAccount] = useState(null);
  const [formData, setFormData] = useState({
    accountNumber: '',
    customerId: '',
    accountType: 'SAVINGS',
    branchCode: 'MAIN001',
    currency: 'INR'
  });

  useEffect(() => {
    fetchAccounts();
    fetchCustomers();
  }, []);

  const fetchAccounts = async () => {
    try {
      const response = await axios.get('/api/v1/accounts');
      setAccounts(response.data);
    } catch (error) {
      console.error('Error fetching accounts:', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchCustomers = async () => {
    try {
      const response = await axios.get('/api/v1/customers');
      setCustomers(response.data);
    } catch (error) {
      console.error('Error fetching customers:', error);
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingAccount) {
        await axios.put(`/api/v1/accounts/${editingAccount.id}`, formData);
      } else {
        await axios.post('/api/v1/accounts', formData);
      }
      fetchAccounts();
      setShowForm(false);
      setEditingAccount(null);
      resetForm();
    } catch (error) {
      console.error('Error saving account:', error);
    }
  };


  const handleApprove = async (id) => {
    try {
      await axios.post(`/api/v1/accounts/${id}/approve`);
      fetchAccounts();
    } catch (error) {
      console.error('Error approving account:', error);
    }
  };

  const handleFreeze = async (id) => {
    const reason = prompt('Enter freeze reason:');
    if (reason) {
      try {
        await axios.post(`/api/v1/accounts/${id}/freeze`, null, {
          params: { reason }
        });
        fetchAccounts();
      } catch (error) {
        console.error('Error freezing account:', error);
      }
    }
  };

  const handleUnfreeze = async (id) => {
    try {
      await axios.post(`/api/v1/accounts/${id}/unfreeze`);
      fetchAccounts();
    } catch (error) {
      console.error('Error unfreezing account:', error);
    }
  };

  const handleClose = async (id) => {
    if (window.confirm('Are you sure you want to close this account?')) {
      try {
        await axios.post(`/api/v1/accounts/${id}/close`);
        fetchAccounts();
      } catch (error) {
        console.error('Error closing account:', error);
      }
    }
  };

  const resetForm = () => {
    setFormData({
      accountNumber: '',
      customerId: '',
      accountType: 'SAVINGS',
      branchCode: 'MAIN001',
      currency: 'INR'
    });
  };

  const handleCancel = () => {
    setShowForm(false);
    setEditingAccount(null);
    resetForm();
  };

  if (loading) {
    return <div className="loading">Loading accounts...</div>;
  }

  return (
    <div className="accounts-page">
      <div className="page-header">
        <h1>Account Management</h1>
        <button className="btn-primary" onClick={() => setShowForm(true)}>
          Open New Account
        </button>
      </div>

      {showForm && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h2>{editingAccount ? 'Edit Account' : 'Open New Account'}</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Account Number *</label>
                  <input
                    type="text"
                    name="accountNumber"
                    value={formData.accountNumber}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Customer *</label>
                  <select
                    name="customerId"
                    value={formData.customerId}
                    onChange={handleInputChange}
                    required
                  >
                    <option value="">Select Customer</option>
                    {customers.map(customer => (
                      <option key={customer.id} value={customer.id}>
                        {customer.customerNumber} - {customer.firstName} {customer.lastName}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="form-group">
                  <label>Account Type *</label>
                  <select
                    name="accountType"
                    value={formData.accountType}
                    onChange={handleInputChange}
                    required
                  >
                    <option value="SAVINGS">Savings Account</option>
                    <option value="CURRENT">Current Account</option>
                    <option value="FD">Fixed Deposit</option>
                    <option value="RD">Recurring Deposit</option>
                  </select>
                </div>
                <div className="form-group">
                  <label>Branch Code *</label>
                  <input
                    type="text"
                    name="branchCode"
                    value={formData.branchCode}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Currency</label>
                  <select
                    name="currency"
                    value={formData.currency}
                    onChange={handleInputChange}
                  >
                    <option value="INR">INR</option>
                    <option value="USD">USD</option>
                    <option value="EUR">EUR</option>
                  </select>
                </div>
              </div>
              <div className="form-actions">
                <button type="submit" className="btn-primary">
                  {editingAccount ? 'Update' : 'Open'} Account
                </button>
                <button type="button" className="btn-secondary" onClick={handleCancel}>
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="accounts-table">
        <table>
          <thead>
            <tr>
              <th>Account Number</th>
              <th>Customer</th>
              <th>Type</th>
              <th>Balance</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {accounts.map(account => (
              <tr key={account.id}>
                <td>{account.accountNumber}</td>
                <td>{account.customerName}</td>
                <td>{account.accountType}</td>
                <td>₹{account.balance?.toLocaleString()}</td>
                <td>
                  <span className={`status ${account.status?.toLowerCase()}`}>
                    {account.status}
                  </span>
                </td>
                <td>
                  <div className="action-buttons">
                    {account.status === 'PENDING' && (
                      <button className="btn-approve" onClick={() => handleApprove(account.id)}>
                        Approve
                      </button>
                    )}
                    {account.status === 'ACTIVE' && !account.frozen && (
                      <button className="btn-freeze" onClick={() => handleFreeze(account.id)}>
                        Freeze
                      </button>
                    )}
                    {account.frozen && (
                      <button className="btn-unfreeze" onClick={() => handleUnfreeze(account.id)}>
                        Unfreeze
                      </button>
                    )}
                    {account.status === 'ACTIVE' && (
                      <button className="btn-close" onClick={() => handleClose(account.id)}>
                        Close
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {accounts.length === 0 && (
          <div className="no-data">No accounts found. Click "Open New Account" to get started.</div>
        )}
      </div>
    </div>
  );
};

export default Accounts;