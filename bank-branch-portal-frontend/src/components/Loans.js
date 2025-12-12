import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Loans.css';

const Loans = () => {
  const [loans, setLoans] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingLoan, setEditingLoan] = useState(null);
  const [formData, setFormData] = useState({
    loanNumber: '',
    customerId: '',
    loanType: 'PERSONAL',
    principalAmount: '',
    interestRate: '',
    termMonths: '',
    applicationDate: '',
    purpose: '',
    collateralDetails: ''
  });

  useEffect(() => {
    fetchLoans();
    fetchCustomers();
  }, []);

  const fetchLoans = async () => {
    try {
      const response = await axios.get('/api/v1/loans');
      setLoans(response.data);
    } catch (error) {
      console.error('Error fetching loans:', error);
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
      if (editingLoan) {
        await axios.put(`/api/v1/loans/${editingLoan.id}`, formData);
      } else {
        await axios.post('/api/v1/loans', formData);
      }
      fetchLoans();
      setShowForm(false);
      setEditingLoan(null);
      resetForm();
    } catch (error) {
      console.error('Error saving loan:', error);
    }
  };

  const handleEdit = (loan) => {
    setEditingLoan(loan);
    setFormData({
      loanNumber: loan.loanNumber || '',
      customerId: loan.customerId?.toString() || '',
      loanType: loan.loanType || 'PERSONAL',
      principalAmount: loan.principalAmount || '',
      interestRate: loan.interestRate || '',
      termMonths: loan.termMonths || '',
      applicationDate: loan.applicationDate || '',
      purpose: loan.purpose || '',
      collateralDetails: loan.collateralDetails || ''
    });
    setShowForm(true);
  };

  const handleApprove = async (id) => {
    try {
      await axios.post(`/api/v1/loans/${id}/approve`);
      fetchLoans();
    } catch (error) {
      console.error('Error approving loan:', error);
    }
  };

  const handleReject = async (id) => {
    if (window.confirm('Are you sure you want to reject this loan?')) {
      try {
        await axios.post(`/api/v1/loans/${id}/reject`);
        fetchLoans();
      } catch (error) {
        console.error('Error rejecting loan:', error);
      }
    }
  };

  const handleDisburse = async (id) => {
    try {
      await axios.post(`/api/v1/loans/${id}/disburse`);
      fetchLoans();
    } catch (error) {
      console.error('Error disbursing loan:', error);
    }
  };

  const resetForm = () => {
    setFormData({
      loanNumber: '',
      customerId: '',
      loanType: 'PERSONAL',
      principalAmount: '',
      interestRate: '',
      termMonths: '',
      applicationDate: '',
      purpose: '',
      collateralDetails: ''
    });
  };

  const handleCancel = () => {
    setShowForm(false);
    setEditingLoan(null);
    resetForm();
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return 'pending';
      case 'APPROVED': return 'approved';
      case 'ACTIVE': return 'active';
      case 'REPAID': return 'repaid';
      case 'REJECTED': return 'rejected';
      case 'DEFAULTED': return 'defaulted';
      default: return '';
    }
  };

  if (loading) {
    return <div className="loading">Loading loans...</div>;
  }

  return (
    <div className="loans-page">
      <div className="page-header">
        <h1>Loan Management</h1>
        <button className="btn-primary" onClick={() => setShowForm(true)}>
          Apply New Loan
        </button>
      </div>

      {showForm && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h2>{editingLoan ? 'Edit Loan' : 'Apply New Loan'}</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-grid">
                <div className="form-group">
                  <label>Loan Number *</label>
                  <input
                    type="text"
                    name="loanNumber"
                    value={formData.loanNumber}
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
                  <label>Loan Type *</label>
                  <select
                    name="loanType"
                    value={formData.loanType}
                    onChange={handleInputChange}
                    required
                  >
                    <option value="PERSONAL">Personal Loan</option>
                    <option value="HOME">Home Loan</option>
                    <option value="CAR">Car Loan</option>
                    <option value="BUSINESS">Business Loan</option>
                  </select>
                </div>
                <div className="form-group">
                  <label>Principal Amount (₹) *</label>
                  <input
                    type="number"
                    name="principalAmount"
                    value={formData.principalAmount}
                    onChange={handleInputChange}
                    min="0"
                    step="0.01"
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Interest Rate (%) *</label>
                  <input
                    type="number"
                    name="interestRate"
                    value={formData.interestRate}
                    onChange={handleInputChange}
                    min="0"
                    step="0.01"
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Term (Months) *</label>
                  <input
                    type="number"
                    name="termMonths"
                    value={formData.termMonths}
                    onChange={handleInputChange}
                    min="1"
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Application Date *</label>
                  <input
                    type="date"
                    name="applicationDate"
                    value={formData.applicationDate}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Purpose</label>
                  <input
                    type="text"
                    name="purpose"
                    value={formData.purpose}
                    onChange={handleInputChange}
                    placeholder="e.g., Home purchase, Education"
                  />
                </div>
                <div className="form-group full-width">
                  <label>Collateral Details</label>
                  <textarea
                    name="collateralDetails"
                    value={formData.collateralDetails}
                    onChange={handleInputChange}
                    rows="3"
                    placeholder="Details of collateral (if any)"
                  />
                </div>
              </div>
              <div className="form-actions">
                <button type="submit" className="btn-primary">
                  {editingLoan ? 'Update' : 'Apply'} Loan
                </button>
                <button type="button" className="btn-secondary" onClick={handleCancel}>
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="loans-table">
        <table>
          <thead>
            <tr>
              <th>Loan Number</th>
              <th>Customer</th>
              <th>Type</th>
              <th>Principal (₹)</th>
              <th>Interest Rate (%)</th>
              <th>Monthly Payment (₹)</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loans.map(loan => (
              <tr key={loan.id}>
                <td>{loan.loanNumber}</td>
                <td>{loan.customerName}</td>
                <td>{loan.loanType}</td>
                <td>{loan.principalAmount?.toLocaleString()}</td>
                <td>{loan.interestRate}%</td>
                <td>{loan.monthlyPayment?.toLocaleString()}</td>
                <td>
                  <span className={`status ${getStatusColor(loan.status)}`}>
                    {loan.status}
                  </span>
                </td>
                <td>
                  <button className="btn-edit" onClick={() => handleEdit(loan)}>
                    Edit
                  </button>
                  {loan.status === 'PENDING' && (
                    <>
                      <button className="btn-approve" onClick={() => handleApprove(loan.id)}>
                        Approve
                      </button>
                      <button className="btn-reject" onClick={() => handleReject(loan.id)}>
                        Reject
                      </button>
                    </>
                  )}
                  {loan.status === 'APPROVED' && (
                    <button className="btn-disburse" onClick={() => handleDisburse(loan.id)}>
                      Disburse
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {loans.length === 0 && (
          <div className="no-data">No loans found. Click "Apply New Loan" to get started.</div>
        )}
      </div>
    </div>
  );
};

export default Loans;