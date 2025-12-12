import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Transactions.css';

const Transactions = () => {
  const [accounts, setAccounts] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [transactionType, setTransactionType] = useState('DEPOSIT');
  const [formData, setFormData] = useState({
    fromAccountId: '',
    toAccountId: '',
    accountId: '',
    amount: '',
    description: ''
  });

  useEffect(() => {
    fetchAccounts();
  }, []);

  const fetchAccounts = async () => {
    try {
      const response = await axios.get('/api/v1/accounts');
      setAccounts(response.data.filter(acc => acc.status === 'ACTIVE'));
    } catch (error) {
      console.error('Error fetching accounts:', error);
    }
  };


  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleTransactionTypeChange = (type) => {
    setTransactionType(type);
    setFormData({
      fromAccountId: '',
      toAccountId: '',
      accountId: '',
      amount: '',
      description: ''
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (transactionType === 'TRANSFER') {
        await axios.post('/api/v1/accounts/transfer', null, {
          params: {
            fromAccountId: formData.fromAccountId,
            toAccountId: formData.toAccountId,
            amount: formData.amount
          }
        });
      } else {
        const endpoint = transactionType === 'DEPOSIT' ? 'credit' : 'debit';
        await axios.post(`/api/v1/accounts/${formData.accountId}/${endpoint}`, null, {
          params: { amount: formData.amount }
        });
      }
      alert('Transaction processed successfully!');
      setShowForm(false);
      resetForm();
      fetchAccounts(); // Refresh account balances
    } catch (error) {
      console.error('Error processing transaction:', error);
      alert('Error processing transaction. Please try again.');
    }
  };

  const resetForm = () => {
    setFormData({
      fromAccountId: '',
      toAccountId: '',
      accountId: '',
      amount: '',
      description: ''
    });
  };

  const handleCancel = () => {
    setShowForm(false);
    resetForm();
  };

  const getAccountDisplay = (accountId) => {
    const account = accounts.find(acc => acc.id === parseInt(accountId));
    if (account) {
      return `${account.accountNumber} - ${account.customerName}`;
    }
    return accountId;
  };

  return (
    <div className="transactions-page">
      <div className="page-header">
        <h1>Transaction Management</h1>
        <button className="btn-primary" onClick={() => setShowForm(true)}>
          Process Transaction
        </button>
      </div>

      <div className="transaction-types">
        <h2>Quick Transaction Types</h2>
        <div className="type-buttons">
          <button
            className={`type-btn ${transactionType === 'DEPOSIT' ? 'active' : ''}`}
            onClick={() => handleTransactionTypeChange('DEPOSIT')}
          >
            Cash Deposit
          </button>
          <button
            className={`type-btn ${transactionType === 'WITHDRAWAL' ? 'active' : ''}`}
            onClick={() => handleTransactionTypeChange('WITHDRAWAL')}
          >
            Cash Withdrawal
          </button>
          <button
            className={`type-btn ${transactionType === 'TRANSFER' ? 'active' : ''}`}
            onClick={() => handleTransactionTypeChange('TRANSFER')}
          >
            Fund Transfer
          </button>
          <button
            className={`type-btn ${transactionType === 'BILL_PAYMENT' ? 'active' : ''}`}
            onClick={() => handleTransactionTypeChange('BILL_PAYMENT')}
          >
            Bill Payment
          </button>
        </div>
      </div>

      {showForm && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h2>Process {transactionType === 'DEPOSIT' ? 'Cash Deposit' : transactionType === 'WITHDRAWAL' ? 'Cash Withdrawal' : transactionType === 'TRANSFER' ? 'Fund Transfer' : 'Bill Payment'}</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-grid">
                {transactionType === 'TRANSFER' ? (
                  <>
                    <div className="form-group">
                      <label>From Account *</label>
                      <select
                        name="fromAccountId"
                        value={formData.fromAccountId}
                        onChange={handleInputChange}
                        required
                      >
                        <option value="">Choose source account</option>
                        {accounts.map(account => (
                          <option key={account.id} value={account.id}>
                            {account.accountNumber} - {account.customerName} (₹{account.balance?.toLocaleString()})
                          </option>
                        ))}
                      </select>
                    </div>
                    <div className="form-group">
                      <label>To Account *</label>
                      <select
                        name="toAccountId"
                        value={formData.toAccountId}
                        onChange={handleInputChange}
                        required
                      >
                        <option value="">Choose destination account</option>
                        {accounts.map(account => (
                          <option key={account.id} value={account.id}>
                            {account.accountNumber} - {account.customerName}
                          </option>
                        ))}
                      </select>
                    </div>
                  </>
                ) : (
                  <div className="form-group">
                    <label>Select Account *</label>
                    <select
                      name="accountId"
                      value={formData.accountId}
                      onChange={handleInputChange}
                      required
                    >
                      <option value="">Choose an account</option>
                      {accounts.map(account => (
                        <option key={account.id} value={account.id}>
                          {account.accountNumber} - {account.customerName} (₹{account.balance?.toLocaleString()})
                        </option>
                      ))}
                    </select>
                  </div>
                )}
                <div className="form-group">
                  <label>Amount (₹) *</label>
                  <input
                    type="number"
                    name="amount"
                    value={formData.amount}
                    onChange={handleInputChange}
                    min="0"
                    step="0.01"
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Description</label>
                  <input
                    type="text"
                    name="description"
                    value={formData.description}
                    onChange={handleInputChange}
                    placeholder="Optional transaction description"
                  />
                </div>
              </div>

              {(formData.accountId || (formData.fromAccountId && formData.toAccountId)) && (
                <div className="transaction-summary">
                  <h3>Transaction Summary</h3>
                  {transactionType === 'TRANSFER' ? (
                    <>
                      <p><strong>From Account:</strong> {getAccountDisplay(formData.fromAccountId)}</p>
                      <p><strong>To Account:</strong> {getAccountDisplay(formData.toAccountId)}</p>
                    </>
                  ) : (
                    <p><strong>Account:</strong> {getAccountDisplay(formData.accountId)}</p>
                  )}
                  <p><strong>Type:</strong> {transactionType === 'DEPOSIT' ? 'Cash Deposit' : transactionType === 'WITHDRAWAL' ? 'Cash Withdrawal' : transactionType === 'TRANSFER' ? 'Fund Transfer' : 'Bill Payment'}</p>
                  <p><strong>Amount:</strong> ₹{formData.amount}</p>
                  {formData.description && (
                    <p><strong>Description:</strong> {formData.description}</p>
                  )}
                </div>
              )}

              <div className="form-actions">
                <button type="submit" className="btn-primary">
                  Process Transaction
                </button>
                <button type="button" className="btn-secondary" onClick={handleCancel}>
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="accounts-overview">
        <h2>Active Accounts Overview</h2>
        <div className="accounts-grid">
          {accounts.map(account => (
            <div key={account.id} className="account-card">
              <h3>{account.accountNumber}</h3>
              <p className="customer-name">{account.customerName}</p>
              <p className="account-type">{account.accountType} Account</p>
              <p className="balance">₹{account.balance?.toLocaleString()}</p>
              <div className="account-actions">
                <button
                  className="btn-deposit"
                  onClick={() => {
                    setTransactionType('DEPOSIT');
                    setFormData({ ...formData, accountId: account.id.toString() });
                    setShowForm(true);
                  }}
                >
                  Deposit
                </button>
                <button
                  className="btn-withdraw"
                  onClick={() => {
                    setTransactionType('WITHDRAWAL');
                    setFormData({ ...formData, accountId: account.id.toString() });
                    setShowForm(true);
                  }}
                >
                  Withdraw
                </button>
              </div>
            </div>
          ))}
        </div>
        {accounts.length === 0 && (
          <div className="no-data">No active accounts found. Create accounts first to process transactions.</div>
        )}
      </div>
    </div>
  );
};

export default Transactions;