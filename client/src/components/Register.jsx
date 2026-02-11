import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService, userService } from '../services/api';

function Register() {
  
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    role: 'EMPLOYEE', 
    department: '',
    manager_id: '',
    jira_id: '',
    employmentType: 'FULL_TIME',
    contractMonths: 6
  });

  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [apiError, setApiError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  const [currentUser, setCurrentUser] = useState(null);
  const [managers, setManagers] = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    setCurrentUser(user);
    fetchManagers();
  }, []);

  const fetchManagers = async () => {
    try {
      const response = await userService.getAllUsers();
      const managerList = response.data.filter(u => 
        u.role === 'MANAGER' || u.role === 'DIRECTOR'
      );
      setManagers(managerList);
    } catch (error) {
      console.error(error);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
    setApiError('');
    setSuccessMessage('');
  };

  const validateForm = () => {
    const newErrors = {};
    
    if (!formData.firstName.trim()) newErrors.firstName = 'First name is required';
    if (!formData.lastName.trim()) newErrors.lastName = 'Last name is required';
    
    if (!formData.email) {
      newErrors.email = 'Email is required';
    } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
      newErrors.email = 'Email should be valid';
    }
    
    if (!formData.password) {
      newErrors.password = 'Password is required';
    } else if (formData.password.length < 6) {
      newErrors.password = 'Password must be at least 6 characters';
    }
    
    if (!formData.role) newErrors.role = 'User role is required';
    
    if (currentUser?.role === 'MANAGER' && formData.role !== 'EMPLOYEE') {
      newErrors.role = 'Managers can only register Employees';
    }
    
    if (!formData.department.trim()) newErrors.department = 'Department is required';
    
    if (formData.manager_id && formData.manager_id < 0) {
      newErrors.manager_id = 'Manager ID should not be negative';
    }
    
    if (formData.jira_id && formData.jira_id.length > 20) {
      newErrors.jira_id = 'JIRA ID cannot exceed 20 characters';
    }
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setApiError('');
    setSuccessMessage('');
    
    if (!validateForm()) {
      return;
    }
    
    setLoading(true);

    try {
      
      const response = await authService.register({
        ...formData,
        manager_id: formData.manager_id ? parseInt(formData.manager_id) : 0
      });
      
      setSuccessMessage(response.data.message || 'User registered successfully!');
      
      
      setFormData({
        firstName: '', lastName: '', email: '', password: '',
        role: 'EMPLOYEE', department: '', manager_id: '', jira_id: '',
        employmentType: 'FULL_TIME',
        contractMonths: 6
      });
      
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      if (err.response?.data?.errors) {
        const backendErrors = err.response.data.errors;
        const formattedErrors = {};
        Object.keys(backendErrors).forEach(key => {
          formattedErrors[key] = backendErrors[key];
        });
        setErrors(formattedErrors);
      } else if (err.response?.data?.message) {
        setApiError(err.response.data.message);
      } else {
        setApiError('Registration failed. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const getRoleOptions = () => {
    if (currentUser?.role === 'DIRECTOR') {
      return ['EMPLOYEE', 'MANAGER', 'DIRECTOR'];
    } else if (currentUser?.role === 'MANAGER') {
      return ['EMPLOYEE'];
    }
    return ['EMPLOYEE'];
  };

  return (
    <div className="d-flex justify-content-center align-items-center min-vh-100 bg-light py-5">
      <div className="card shadow-lg p-4" style={{ width: '100%', maxWidth: '700px', borderRadius: '15px' }}>
        <div className="card-body">
          
          <div className="text-center mb-4">
            <h2 className="fw-bold text-primary">📝 Register New User</h2>
            <p className="text-muted">Create account</p>
          </div>

          {apiError && (
            <div className="alert alert-danger d-flex align-items-center" role="alert">
              <i className="bi bi-exclamation-triangle-fill me-2"></i>
              <div>{apiError}</div>
            </div>
          )}

          {successMessage && (
            <div className="alert alert-success d-flex align-items-center" role="alert">
              <i className="bi bi-check-circle-fill me-2"></i>
              <div>{successMessage}</div>
            </div>
          )}

          <form onSubmit={handleSubmit} noValidate>
            
            <div className="row g-3">
              {/* First Name */}
              <div className="col-md-6">
                <label htmlFor="firstName" className="form-label fw-semibold">First Name *</label>
                <input
                  type="text"
                  className={`form-control form-control-lg ${errors.firstName ? 'is-invalid' : ''}`}
                  id="firstName"
                  name="firstName"
                  value={formData.firstName}
                  onChange={handleChange}
                  placeholder="First Name"
                />
                {errors.firstName && <div className="invalid-feedback">{errors.firstName}</div>}
              </div>

              {/* Last Name */}
              <div className="col-md-6">
                <label htmlFor="lastName" className="form-label fw-semibold">Last Name *</label>
                <input
                  type="text"
                  className={`form-control form-control-lg ${errors.lastName ? 'is-invalid' : ''}`}
                  id="lastName"
                  name="lastName"
                  value={formData.lastName}
                  onChange={handleChange}
                  placeholder="Last Name"
                />
                {errors.lastName && <div className="invalid-feedback">{errors.lastName}</div>}
              </div>

              {/* Email */}
              <div className="col-12">
                <label htmlFor="email" className="form-label fw-semibold">Email Address *</label>
                <input
                  type="email"
                  className={`form-control form-control-lg ${errors.email ? 'is-invalid' : ''}`}
                  id="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  placeholder="Enter email address"
                  autoComplete="email"
                />
                {errors.email && <div className="invalid-feedback">{errors.email}</div>}
              </div>

              {/* Password */}
              <div className="col-12">
                <label htmlFor="password" className="form-label fw-semibold">Password *</label>
                <input
                  type="password"
                  className={`form-control form-control-lg ${errors.password ? 'is-invalid' : ''}`}
                  id="password"
                  name="password"
                  value={formData.password}
                  onChange={handleChange}
                  placeholder="Min 6 characters"
                  autoComplete="new-password"
                />
                {errors.password && <div className="invalid-feedback">{errors.password}</div>}
              </div>

              {/* Role */}
              <div className="col-md-6">
                <label htmlFor="role" className="form-label fw-semibold">Role *</label>
                <select
                  className={`form-select form-select-lg ${errors.role ? 'is-invalid' : ''}`}
                  id="role"
                  name="role"
                  value={formData.role}
                  onChange={handleChange}
                >
                  {getRoleOptions().map(role => (
                    <option key={role} value={role}>{role}</option>
                  ))}
                </select>
                {errors.role && <div className="invalid-feedback">{errors.role}</div>}
                {currentUser?.role === 'MANAGER' && (
                  <div className="form-text text-muted">Managers can only create Employees</div>
                )}
              </div>

              {/* Department */}
              <div className="col-md-6">
                <label htmlFor="department" className="form-label fw-semibold">Department *</label>
                <input
                  type="text"
                  className={`form-control form-control-lg ${errors.department ? 'is-invalid' : ''}`}
                  id="department"
                  name="department"
                  value={formData.department}
                  onChange={handleChange}
                  placeholder="e.g. IT"
                />
                {errors.department && <div className="invalid-feedback">{errors.department}</div>}
              </div>

              
              <div className="col-md-6">
                <label htmlFor="employmentType" className="form-label fw-semibold">Employment Type</label>
                <select
                  className="form-select form-select-lg"
                  id="employmentType"
                  name="employmentType"
                  value={formData.employmentType}
                  onChange={handleChange}
                >
                  <option value="FULL_TIME">Full Time</option>
                  <option value="CONTRACT">Contractual</option>
                </select>
              </div>

              {formData.employmentType === 'CONTRACT' && (
                <div className="col-md-6">
                  <label htmlFor="contractMonths" className="form-label fw-semibold">Contract Duration</label>
                  <select
                    className="form-select form-select-lg"
                    id="contractMonths"
                    name="contractMonths"
                    value={formData.contractMonths}
                    onChange={handleChange}
                  >
                    <option value="3">3 Months</option>
                    <option value="6">6 Months</option>
                    <option value="12">1 Year</option>
                  </select>
                </div>
              )}
              

             
              <div className="col-md-6">
                <label htmlFor="manager_id" className="form-label fw-semibold">Manager</label>
                <select
                  className={`form-select form-select-lg ${errors.manager_id ? 'is-invalid' : ''}`}
                  id="manager_id"
                  name="manager_id"
                  value={formData.manager_id}
                  onChange={handleChange}
                >
                  <option value="">Select Manager</option>
                  {managers.map(manager => (
                    <option key={manager.id} value={manager.id}>
                      {manager.firstName} {manager.lastName} ({manager.role})
                    </option>
                  ))}
                </select>
                {errors.manager_id && <div className="invalid-feedback">{errors.manager_id}</div>}
              </div>

              
              <div className="col-md-6">
                <label htmlFor="jira_id" className="form-label fw-semibold">JIRA ID (Optional)</label>
                <input
                  type="text"
                  className={`form-control form-control-lg ${errors.jira_id ? 'is-invalid' : ''}`}
                  id="jira_id"
                  name="jira_id"
                  value={formData.jira_id}
                  onChange={handleChange}
                  placeholder="Max 20 chars"
                  maxLength="20"
                />
                {errors.jira_id && <div className="invalid-feedback">{errors.jira_id}</div>}
              </div>
            </div>

            {/* Buttons */}
            <div className="d-grid gap-2 mt-4">
              <button type="submit" className="btn btn-primary btn-lg fw-bold" disabled={loading}>
                {loading ? (
                  <>
                    <span className="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                    Registering...
                  </>
                ) : (
                  '✓ Register User'
                )}
              </button>
              
              <button 
                type="button" 
                className="btn btn-outline-secondary btn-lg" 
                onClick={() => navigate('/dashboard')}
              >
                ← Back to Dashboard
              </button>
            </div>

          </form>
        </div>
      </div>
    </div>
  );
}

export default Register;