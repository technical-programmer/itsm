import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { taskSheetService } from '../services/api';

function TaskApprovals() {
  const [currentUser, setCurrentUser] = useState(null);
  const [pendingSheets, setPendingSheets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedSheet, setSelectedSheet] = useState(null);
  const [showApprovalModal, setShowApprovalModal] = useState(false);
  const [managerComments, setManagerComments] = useState('');
  const [actionType, setActionType] = useState(''); // 'approve' or 'reject'
  
  const navigate = useNavigate();

  useEffect(() => {
    fetchCurrentUser();
    fetchPendingApprovals();
  }, []);

  const fetchCurrentUser = () => {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      const user = JSON.parse(userStr);
      setCurrentUser(user);
      
      if (user.role !== 'MANAGER' && user.role !== 'DIRECTOR') {
        alert('Access denied. Only managers can view this page.');
        navigate('/dashboard');
      }
    } else {
      navigate('/login');
    }
  };

  const fetchPendingApprovals = async () => {
    try {
      const response = await taskSheetService.getPendingApprovals();
      setPendingSheets(response.data);
    } catch (error) {
      console.error('Error fetching pending approvals:', error);
      if (error.response?.status === 403) {
        alert('You do not have permission to view pending approvals');
        navigate('/dashboard');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleViewDetails = (sheet) => {
    setSelectedSheet(sheet);
  };

  const handleCloseDetails = () => {
    setSelectedSheet(null);
  };

  const openApprovalModal = (sheet, action) => {
    setSelectedSheet(sheet);
    setActionType(action);
    setManagerComments('');
    setShowApprovalModal(true);
  };

  const closeApprovalModal = () => {
    setShowApprovalModal(false);
    setSelectedSheet(null);
    setManagerComments('');
    setActionType('');
  };

  const handleApprovalSubmit = async () => {
    if (!selectedSheet) return;

    try {
      if (actionType === 'approve') {
        await taskSheetService.approveTaskSheet(selectedSheet.taskSheetId, managerComments);
        alert('Task sheet approved successfully!');
      } else if (actionType === 'reject') {
        if (!managerComments.trim()) {
          alert('Please provide a reason for rejection');
          return;
        }
        await taskSheetService.rejectTaskSheet(selectedSheet.taskSheetId, managerComments);
        alert('Task sheet rejected successfully!');
      }
      
      closeApprovalModal();
      fetchPendingApprovals();
    } catch (error) {
      alert(error.response?.data?.error || 'Failed to process approval');
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    navigate('/login');
  };

  const getStatusBadge = (status) => {
    const badges = {
      DRAFT: 'bg-secondary',
      SUBMITTED: 'bg-primary',
      APPROVED: 'bg-success',
      REJECTED: 'bg-danger'
    };
    return badges[status] || 'bg-secondary';
  };

  return (
    <div className="container-fluid bg-light min-vh-100 p-4">
      
      {/* Header */}
      <header className="d-flex justify-content-between align-items-center mb-4 bg-white p-4 rounded shadow-sm">
        <div>
          <h1 className="m-0 text-warning">✅ Pending Task Sheet Approvals</h1>
          <p className="text-muted mb-0">Review and approve submitted task sheets</p>
        </div>
        <div className="d-flex gap-2">
          <button onClick={() => navigate('/task-sheets')} className="btn btn-outline-primary">
            📋 My Tasks
          </button>
          <button onClick={() => navigate('/dashboard')} className="btn btn-outline-secondary">
            👥 Dashboard
          </button>
          <button onClick={handleLogout} className="btn btn-outline-danger">
            🚪 Logout
          </button>
        </div>
      </header>

      {/* Pending Approvals */}
      {loading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
        </div>
      ) : pendingSheets.length === 0 ? (
        <div className="card shadow-sm border-0 text-center py-5">
          <div className="card-body">
            <h4 className="text-muted">✨ No Pending Approvals</h4>
            <p>All task sheets have been reviewed!</p>
          </div>
        </div>
      ) : (
        <div className="card shadow-sm border-0">
          <div className="card-body p-0">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr>
                  <th>Employee</th>
                  <th>Email</th>
                  <th>Date</th>
                  {/* <th>Total Hours</th> */}
                  <th>Tasks</th>
                  <th>Submitted At</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {pendingSheets.map((sheet) => (
                  <tr key={sheet.taskSheetId}>
                    <td>{sheet.userFullName}</td>
                    <td>{sheet.userEmail}</td>
                    <td>{new Date(sheet.taskDate).toLocaleDateString()}</td>
                    {/* <td>{sheet.totalHours} hrs</td> */}
                    <td>{sheet.tasks.length}</td>
                    <td>{new Date(sheet.submittedAt).toLocaleString()}</td>
                    <td>
                      <div className="d-flex gap-2">
                        <button
                          className="btn btn-sm btn-outline-info"
                          onClick={() => handleViewDetails(sheet)}
                        >
                          👁️ View
                        </button>
                        <button
                          className="btn btn-sm btn-success"
                          onClick={() => openApprovalModal(sheet, 'approve')}
                        >
                          ✔️ Approve
                        </button>
                        <button
                          className="btn btn-sm btn-danger"
                          onClick={() => openApprovalModal(sheet, 'reject')}
                        >
                          ✖️ Reject
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* View Details Modal */}
      {selectedSheet && !showApprovalModal && (
        <div style={{
          position: 'fixed', top: 0, left: 0, width: '100%', height: '100%',
          backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', 
          justifyContent: 'center', alignItems: 'center', zIndex: 1000,
          overflowY: 'auto', padding: '20px'
        }}>
          <div className="bg-white p-4 rounded shadow-lg" style={{width: '900px', maxHeight: '90vh', overflowY: 'auto'}}>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h3>📋 Task Sheet Details</h3>
              <button className="btn btn-sm btn-outline-secondary" onClick={handleCloseDetails}>
                ✖️ Close
              </button>
            </div>

            <div className="row mb-3">
              <div className="col-md-6">
                <strong>Employee:</strong> {selectedSheet.userFullName}
              </div>
              <div className="col-md-6">
                <strong>Email:</strong> {selectedSheet.userEmail}
              </div>
            </div>

            <div className="row mb-3">
              <div className="col-md-6">
                <strong>Date:</strong> {new Date(selectedSheet.taskDate).toLocaleDateString()}
              </div>
              <div className="col-md-6">
                <strong>Status:</strong> <span className={`badge ${getStatusBadge(selectedSheet.status)}`}>
                  {selectedSheet.status}
                </span>
              </div>
            </div>

            {/* <div className="row mb-3">
              <div className="col-md-6">
                <strong>Total Hours:</strong> {selectedSheet.totalHours}
              </div>
              <div className="col-md-6">
                <strong>Submitted:</strong> {new Date(selectedSheet.submittedAt).toLocaleString()}
              </div>
            </div> */}

            <div className="mb-3">
              <strong>Submitted:</strong> {new Date(selectedSheet.submittedAt).toLocaleString()}
            </div>

            {selectedSheet.comments && (
              <div className="mb-3">
                <strong>Employee Comments:</strong>
                <p className="border p-2 rounded bg-light">{selectedSheet.comments}</p>
              </div>
            )}

            <h5 className="mt-4 mb-3">Tasks:</h5>
            <div className="table-responsive">
              <table className="table table-bordered table-sm">
                <thead className="table-light">
                  <tr>
                    <th>#</th>
                    <th>Description</th>
                    {/* <th>Planned</th>
                    <th>Actual</th> */}
                    <th>Status</th>
                    <th>Priority</th>
                    <th>Progress</th>
                    <th>Notes</th>
                  </tr>
                </thead>
                <tbody>
                  {selectedSheet.tasks.map((task, idx) => (
                    <tr key={idx}>
                      <td>{idx + 1}</td>
                      <td>{task.taskDescription}</td>
                      {/* <td>{task.plannedHours} hrs</td>
                      <td>{task.actualHours || '-'}</td> */}
                      <td><span className="badge bg-info">{task.status}</span></td>
                      <td><span className="badge bg-secondary">{task.priority}</span></td>
                      <td>{task.completionPercentage}%</td>
                      <td>{task.notes || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="d-flex justify-content-end gap-2 mt-4">
              <button
                className="btn btn-success"
                onClick={() => openApprovalModal(selectedSheet, 'approve')}
              >
                 Approve
              </button>
              <button
                className="btn btn-danger"
                onClick={() => openApprovalModal(selectedSheet, 'reject')}
              >
                 Reject
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Approval/Rejection Modal */}
      {showApprovalModal && (
        <div style={{
          position: 'fixed', top: 0, left: 0, width: '100%', height: '100%',
          backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', 
          justifyContent: 'center', alignItems: 'center', zIndex: 1050
        }}>
          <div className="bg-white p-4 rounded shadow-lg" style={{width: '500px'}}>
            <h4 className="mb-3">
              {actionType === 'approve' ? '✔️ Approve Task Sheet' : '✖️ Reject Task Sheet'}
            </h4>
            
            <p><strong>Employee:</strong> {selectedSheet.userFullName}</p>
            <p><strong>Date:</strong> {new Date(selectedSheet.taskDate).toLocaleDateString()}</p>
            
            <div className="mb-3">
              <label className="form-label">
                Manager Comments {actionType === 'reject' && <span className="text-danger">*</span>}
              </label>
              <textarea
                className="form-control"
                rows="4"
                value={managerComments}
                onChange={(e) => setManagerComments(e.target.value)}
                placeholder={actionType === 'approve' 
                  ? 'Optional feedback for the employee...' 
                  : 'Please provide reason for rejection...'}
                required={actionType === 'reject'}
              />
            </div>

            <div className="d-flex justify-content-end gap-2">
              <button className="btn btn-secondary" onClick={closeApprovalModal}>
                Cancel
              </button>
              <button 
                className={`btn ${actionType === 'approve' ? 'btn-success' : 'btn-danger'}`}
                onClick={handleApprovalSubmit}
              >
                {actionType === 'approve' ? '✔️ Approve' : '✖️ Reject'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default TaskApprovals;