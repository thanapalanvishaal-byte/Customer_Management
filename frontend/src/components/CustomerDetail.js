import React, { useState, useEffect } from 'react';
import { customerApi } from '../services/api';

export default function CustomerDetail({ customerId, onEdit, onBack }) {
  const [customer, setCustomer] = useState(null);
  const [loading, setLoading]   = useState(true);

  useEffect(() => {
    setLoading(true);
    customerApi.getById(customerId)
      .then(r => setCustomer(r.data))
      .finally(() => setLoading(false));
  }, [customerId]);

  if (loading) return <div className="loading">Loading…</div>;
  if (!customer) return <div className="error">Customer not found.</div>;

  return (
    <div className="customer-detail">
      <div className="detail-header">
        <button className="btn-back" onClick={onBack}>← Back</button>
        <button className="btn-primary" onClick={() => onEdit(customerId)}>Edit</button>
      </div>

      <div className="detail-card">
        <div className="detail-name">{customer.name}</div>
        <div className="detail-nic">{customer.nicNumber}</div>
      </div>

      <div className="detail-sections">
        <div className="detail-section">
          <h3>Basic Information</h3>
          <dl>
            <dt>Date of Birth</dt><dd>{customer.dateOfBirth}</dd>
            <dt>Created</dt><dd>{customer.createdAt}</dd>
            <dt>Updated</dt><dd>{customer.updatedAt}</dd>
          </dl>
        </div>

        <div className="detail-section">
          <h3>Mobile Numbers</h3>
          {customer.mobileNumbers.length
            ? <ul>{customer.mobileNumbers.map((m, i) => <li key={i}>{m}</li>)}</ul>
            : <p className="empty">No mobile numbers</p>}
        </div>

        <div className="detail-section">
          <h3>Addresses</h3>
          {customer.addresses.length
            ? customer.addresses.map((a, i) => (
                <div key={i} className="address-card">
                  <div>{a.addressLine1}</div>
                  {a.addressLine2 && <div>{a.addressLine2}</div>}
                  <div>{a.cityName}, {a.countryName}</div>
                </div>
              ))
            : <p className="empty">No addresses</p>}
        </div>

        <div className="detail-section">
          <h3>Family Members</h3>
          {customer.familyMembers.length
            ? <div className="family-list">
                {customer.familyMembers.map(f => (
                  <div key={f.id} className="family-chip">
                    <strong>{f.name}</strong>
                    <span>{f.nicNumber}</span>
                  </div>
                ))}
              </div>
            : <p className="empty">No family members linked</p>}
        </div>
      </div>
    </div>
  );
}
