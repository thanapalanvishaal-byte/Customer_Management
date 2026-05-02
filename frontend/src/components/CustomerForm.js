import React, { useState, useEffect } from 'react';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';
import { customerApi, referenceApi } from '../services/api';

const emptyAddress = () => ({ addressLine1: '', addressLine2: '', cityId: '' });
const emptyMobile  = () => ({ number: '' });

export default function CustomerForm({ customerId, onSuccess, onCancel }) {
  const isEdit = !!customerId;

  const [form, setForm] = useState({
    name: '', dateOfBirth: null, nicNumber: '',
    mobileNumbers: [emptyMobile()],
    addresses: [],
    familyMemberIds: [],
  });
  const [cities, setCities] = useState([]);
  const [familySearch, setFamilySearch] = useState('');
  const [familyResults, setFamilyResults] = useState([]);
  const [selectedFamily, setSelectedFamily] = useState([]);
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});

  // Load reference data & existing customer
  useEffect(() => {
    referenceApi.getCities().then(r => setCities(r.data));
    if (isEdit) {
      customerApi.getById(customerId).then(r => {
        const c = r.data;
        setForm({
          name: c.name,
          dateOfBirth: c.dateOfBirth ? new Date(c.dateOfBirth) : null,
          nicNumber: c.nicNumber,
          mobileNumbers: c.mobileNumbers.length
            ? c.mobileNumbers.map(n => ({ number: n }))
            : [emptyMobile()],
          addresses: c.addresses.map(a => ({
            addressLine1: a.addressLine1,
            addressLine2: a.addressLine2 || '',
            cityId: a.cityId,
          })),
          familyMemberIds: c.familyMembers.map(f => f.id),
        });
        setSelectedFamily(c.familyMembers);
      });
    }
  }, [customerId, isEdit]);

  // Family member search
  useEffect(() => {
    if (!familySearch.trim()) { setFamilyResults([]); return; }
    const t = setTimeout(() => {
      customerApi.list({ search: familySearch, size: 5 })
        .then(r => setFamilyResults(
          r.data.content.filter(c =>
            c.id !== customerId && !form.familyMemberIds.includes(c.id)
          )
        ));
    }, 300);
    return () => clearTimeout(t);
  }, [familySearch, customerId, form.familyMemberIds]);

  const validate = () => {
    const e = {};
    if (!form.name.trim()) e.name = 'Name is required';
    if (!form.dateOfBirth) e.dateOfBirth = 'Date of birth is required';
    if (!form.nicNumber.trim()) e.nicNumber = 'NIC number is required';
    form.addresses.forEach((a, i) => {
      if (!a.addressLine1.trim()) e[`addr_${i}`] = 'Address Line 1 required';
      if (!a.cityId) e[`city_${i}`] = 'City required';
    });
    return e;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const errs = validate();
    if (Object.keys(errs).length) { setErrors(errs); return; }
    setLoading(true);
    try {
      const payload = {
        ...form,
        dateOfBirth: form.dateOfBirth
          ? form.dateOfBirth.toISOString().split('T')[0] : null,
        mobileNumbers: form.mobileNumbers.filter(m => m.number.trim()),
        familyMemberIds: form.familyMemberIds,
      };
      if (isEdit) await customerApi.update(customerId, payload);
      else await customerApi.create(payload);
      onSuccess();
    } catch (err) {
      setErrors({ submit: err.message });
    } finally {
      setLoading(false);
    }
  };

  // ── Field helpers ─────────────────────────────────────────

  const addMobile  = () => setForm(f => ({ ...f, mobileNumbers: [...f.mobileNumbers, emptyMobile()] }));
  const removeMobile = (i) => setForm(f => ({ ...f, mobileNumbers: f.mobileNumbers.filter((_, idx) => idx !== i) }));
  const updateMobile = (i, val) => setForm(f => {
    const mn = [...f.mobileNumbers]; mn[i] = { number: val }; return { ...f, mobileNumbers: mn };
  });

  const addAddress = () => setForm(f => ({ ...f, addresses: [...f.addresses, emptyAddress()] }));
  const removeAddress = (i) => setForm(f => ({ ...f, addresses: f.addresses.filter((_, idx) => idx !== i) }));
  const updateAddress = (i, field, val) => setForm(f => {
    const addrs = [...f.addresses]; addrs[i] = { ...addrs[i], [field]: val }; return { ...f, addresses: addrs };
  });

  const addFamily = (member) => {
    setSelectedFamily(prev => [...prev, member]);
    setForm(f => ({ ...f, familyMemberIds: [...f.familyMemberIds, member.id] }));
    setFamilySearch(''); setFamilyResults([]);
  };
  const removeFamily = (id) => {
    setSelectedFamily(prev => prev.filter(m => m.id !== id));
    setForm(f => ({ ...f, familyMemberIds: f.familyMemberIds.filter(mid => mid !== id) }));
  };

  // ── Grouped cities ────────────────────────────────────────

  const cityGroups = cities.reduce((acc, c) => {
    (acc[c.countryName] = acc[c.countryName] || []).push(c);
    return acc;
  }, {});

  return (
    <form onSubmit={handleSubmit} className="customer-form">
      <h2>{isEdit ? 'Edit Customer' : 'New Customer'}</h2>

      {errors.submit && <div className="error-banner">{errors.submit}</div>}

      {/* Basic Fields */}
      <div className="form-section">
        <h3>Basic Information</h3>
        <div className="form-row">
          <div className="form-group">
            <label>Name *</label>
            <input value={form.name} onChange={e => setForm(f => ({...f, name: e.target.value}))}
                   className={errors.name ? 'error' : ''} />
            {errors.name && <span className="field-error">{errors.name}</span>}
          </div>
          <div className="form-group">
            <label>Date of Birth *</label>
            <DatePicker
              selected={form.dateOfBirth}
              onChange={d => setForm(f => ({...f, dateOfBirth: d}))}
              dateFormat="yyyy-MM-dd"
              showYearDropdown maxDate={new Date()}
              className={errors.dateOfBirth ? 'error' : ''}
              placeholderText="yyyy-MM-dd"
            />
            {errors.dateOfBirth && <span className="field-error">{errors.dateOfBirth}</span>}
          </div>
          <div className="form-group">
            <label>NIC Number *</label>
            <input value={form.nicNumber} onChange={e => setForm(f => ({...f, nicNumber: e.target.value}))}
                   className={errors.nicNumber ? 'error' : ''} />
            {errors.nicNumber && <span className="field-error">{errors.nicNumber}</span>}
          </div>
        </div>
      </div>

      {/* Mobile Numbers */}
      <div className="form-section">
        <div className="section-header">
          <h3>Mobile Numbers</h3>
          <button type="button" className="btn-add" onClick={addMobile}>+ Add</button>
        </div>
        {form.mobileNumbers.map((m, i) => (
          <div key={i} className="form-row removable">
            <input placeholder="+94771234567" value={m.number}
                   onChange={e => updateMobile(i, e.target.value)} />
            {form.mobileNumbers.length > 1 &&
              <button type="button" className="btn-remove" onClick={() => removeMobile(i)}>✕</button>}
          </div>
        ))}
      </div>

      {/* Addresses */}
      <div className="form-section">
        <div className="section-header">
          <h3>Addresses</h3>
          <button type="button" className="btn-add" onClick={addAddress}>+ Add</button>
        </div>
        {form.addresses.map((a, i) => (
          <div key={i} className="address-block">
            <div className="address-header">
              <span>Address {i + 1}</span>
              <button type="button" className="btn-remove" onClick={() => removeAddress(i)}>✕</button>
            </div>
            <div className="form-row">
              <div className="form-group flex-2">
                <label>Address Line 1 *</label>
                <input value={a.addressLine1}
                       onChange={e => updateAddress(i, 'addressLine1', e.target.value)}
                       className={errors[`addr_${i}`] ? 'error' : ''} />
                {errors[`addr_${i}`] && <span className="field-error">{errors[`addr_${i}`]}</span>}
              </div>
              <div className="form-group flex-2">
                <label>Address Line 2</label>
                <input value={a.addressLine2} onChange={e => updateAddress(i, 'addressLine2', e.target.value)} />
              </div>
              <div className="form-group">
                <label>City *</label>
                <select value={a.cityId} onChange={e => updateAddress(i, 'cityId', e.target.value)}
                        className={errors[`city_${i}`] ? 'error' : ''}>
                  <option value="">-- Select City --</option>
                  {Object.entries(cityGroups).map(([country, citiesInCountry]) => (
                    <optgroup key={country} label={country}>
                      {citiesInCountry.map(c => (
                        <option key={c.id} value={c.id}>{c.name}</option>
                      ))}
                    </optgroup>
                  ))}
                </select>
                {errors[`city_${i}`] && <span className="field-error">{errors[`city_${i}`]}</span>}
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Family Members */}
      <div className="form-section">
        <h3>Family Members</h3>
        <div className="family-search">
          <input
            placeholder="Search customer by name or NIC..."
            value={familySearch}
            onChange={e => setFamilySearch(e.target.value)}
          />
          {familyResults.length > 0 && (
            <div className="family-dropdown">
              {familyResults.map(c => (
                <div key={c.id} className="family-result" onClick={() => addFamily(c)}>
                  <strong>{c.name}</strong> <span>{c.nicNumber}</span>
                </div>
              ))}
            </div>
          )}
        </div>
        <div className="family-tags">
          {selectedFamily.map(f => (
            <span key={f.id} className="family-tag">
              {f.name}
              <button type="button" onClick={() => removeFamily(f.id)}>✕</button>
            </span>
          ))}
        </div>
      </div>

      {/* Actions */}
      <div className="form-actions">
        <button type="button" className="btn-secondary" onClick={onCancel}>Cancel</button>
        <button type="submit" className="btn-primary" disabled={loading}>
          {loading ? 'Saving…' : isEdit ? 'Update Customer' : 'Create Customer'}
        </button>
      </div>
    </form>
  );
}
