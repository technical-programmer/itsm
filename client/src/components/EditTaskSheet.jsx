import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { taskSheetService } from '../services/api';

function EditTaskSheet() {
  const navigate = useNavigate();
  const { id } = useParams();
  const [loading, setLoading] = useState(true);
  const [formData, setFormData] = useState({
    taskDate: '',
    comments: '',
    tasks: []
  });

  useEffect(() => {
    fetchTaskSheet();
  }, [id]);

  const fetchTaskSheet = async () => {
    try {
      const response = await taskSheetService.getTaskSheetById(id);
      const sheet = response.data;
      
      if (sheet.status !== 'DRAFT') {
        alert('Only draft task sheets can be edited');
        navigate('/task-sheets');
        return;
      }

      setFormData({
        taskDate: sheet.taskDate,
        comments: sheet.comments || '',
        tasks: sheet.tasks.map(task => ({
          taskDescription: task.taskDescription,
          // plannedHours: task.plannedHours,
          // actualHours: task.actualHours || '',
          status: task.status,
          priority: task.priority,
          completionPercentage: task.completionPercentage,
          notes: task.notes || ''
        }))
      });
    } catch (error) {
      alert(error.response?.data?.error || 'Failed to fetch task sheet');
      navigate('/task-sheets');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleTaskChange = (index, field, value) => {
    const newTasks = [...formData.tasks];
    newTasks[index][field] = value;
    setFormData({ ...formData, tasks: newTasks });
  };

  const addTask = () => {
    setFormData({
      ...formData,
      tasks: [
        ...formData.tasks,
        {
          taskDescription: '',
          // plannedHours: '',
          // actualHours: '',
          status: 'PENDING',
          priority: 'MEDIUM',
          completionPercentage: 0,
          notes: ''
        }
      ]
    });
  };

  const removeTask = (index) => {
    const newTasks = formData.tasks.filter((_, i) => i !== index);
    setFormData({ ...formData, tasks: newTasks });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (formData.tasks.length === 0) {
      alert('Please add at least one task');
      return;
    }

    for (let task of formData.tasks) {
      if (!task.taskDescription.trim()) {
        alert('All tasks must have a description');
        return;
      }
      // if (!task.plannedHours || parseFloat(task.plannedHours) <= 0) {
      //   alert('All tasks must have valid planned hours');
      //   return;
      // }
    }

    try {
      const payload = {
        taskDate: formData.taskDate,
        comments: formData.comments,
        tasks: formData.tasks.map(task => ({
          ...task,
          // plannedHours: parseFloat(task.plannedHours),
          // actualHours: task.actualHours ? parseFloat(task.actualHours) : null,
          completionPercentage: parseInt(task.completionPercentage) || 0
        }))
      };

      await taskSheetService.updateTaskSheet(id, payload);
      alert('Task sheet updated successfully!');
      navigate('/task-sheets');
    } catch (error) {
      alert(error.response?.data?.error || 'Failed to update task sheet');
    }
  };

  if (loading) {
    return (
      <div className="container-fluid bg-light min-vh-100 d-flex justify-content-center align-items-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="container-fluid bg-light min-vh-100 p-4">
      <div className="row justify-content-center">
        <div className="col-lg-10">
          
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h2 className="text-primary">✏️ Edit Task Sheet</h2>
            <button className="btn btn-outline-secondary" onClick={() => navigate('/task-sheets')}>
              ⬅️ Back
            </button>
          </div>

          <div className="card shadow-sm border-0">
            <div className="card-body p-4">
              <form onSubmit={handleSubmit}>
                
                <div className="row mb-4">
                  <div className="col-md-6">
                    <label className="form-label fw-bold">Task Date *</label>
                    <input
                      type="date"
                      className="form-control"
                      name="taskDate"
                      value={formData.taskDate}
                      disabled
                    />
                    <small className="text-muted">Task date cannot be changed</small>
                  </div>
                  <div className="col-md-6">
                    <label className="form-label fw-bold">Overall Comments</label>
                    <textarea
                      className="form-control"
                      name="comments"
                      rows="3"
                      value={formData.comments}
                      onChange={handleChange}
                      placeholder="Any general notes for the day..."
                    />
                  </div>
                </div>

                <hr />

                <div className="d-flex justify-content-between align-items-center mb-3">
                  <h5 className="mb-0">📝 Tasks</h5>
                  <button type="button" className="btn btn-sm btn-primary" onClick={addTask}>
                    ➕ Add Task
                  </button>
                </div>

                {formData.tasks.map((task, index) => (
                  <div key={index} className="card mb-3 border-start border-primary border-4">
                    <div className="card-body">
                      <div className="d-flex justify-content-between align-items-center mb-3">
                        <h6 className="mb-0">Task {index + 1}</h6>
                        {formData.tasks.length > 1 && (
                          <button
                            type="button"
                            className="btn btn-sm btn-outline-danger"
                            onClick={() => removeTask(index)}
                          >
                            🗑️ Remove
                          </button>
                        )}
                      </div>

                      <div className="row g-3">
                        <div className="col-12">
                          <label className="form-label">Task Description *</label>
                          <textarea
                            className="form-control"
                            rows="2"
                            value={task.taskDescription}
                            onChange={(e) => handleTaskChange(index, 'taskDescription', e.target.value)}
                            placeholder="Describe the task..."
                            required
                          />
                        </div>

                        {/* <div className="col-md-3">
                          <label className="form-label">Planned Hours *</label>
                          <input
                            type="number"
                            className="form-control"
                            step="0.5"
                            min="0.5"
                            max="24"
                            value={task.plannedHours}
                            onChange={(e) => handleTaskChange(index, 'plannedHours', e.target.value)}
                            required
                          />
                        </div> */}

                        {/* <div className="col-md-3">
                          <label className="form-label">Actual Hours</label>
                          <input
                            type="number"
                            className="form-control"
                            step="0.5"
                            min="0"
                            max="24"
                            value={task.actualHours}
                            onChange={(e) => handleTaskChange(index, 'actualHours', e.target.value)}
                          />
                        </div> */}

                        <div className="col-md-3">
                          <label className="form-label">Priority</label>
                          <select
                            className="form-select"
                            value={task.priority}
                            onChange={(e) => handleTaskChange(index, 'priority', e.target.value)}
                          >
                            <option value="LOW">Low</option>
                            <option value="MEDIUM">Medium</option>
                            <option value="HIGH">High</option>
                            <option value="URGENT">Urgent</option>
                          </select>
                        </div>

                        <div className="col-md-3">
                          <label className="form-label">Status</label>
                          <select
                            className="form-select"
                            value={task.status}
                            onChange={(e) => handleTaskChange(index, 'status', e.target.value)}
                          >
                            <option value="PENDING">Pending</option>
                            <option value="IN_PROGRESS">In Progress</option>
                            <option value="COMPLETED">Completed</option>
                            <option value="BLOCKED">Blocked</option>
                          </select>
                        </div>

                        <div className="col-md-6">
                          <label className="form-label">Completion %</label>
                          <input
                            type="range"
                            className="form-range"
                            min="0"
                            max="100"
                            step="10"
                            value={task.completionPercentage}
                            onChange={(e) => handleTaskChange(index, 'completionPercentage', e.target.value)}
                          />
                          <div className="text-center mt-1">
                            <strong>{task.completionPercentage}%</strong>
                          </div>
                        </div>

                        <div className="col-md-6">
                          <label className="form-label">Notes</label>
                          <textarea
                            className="form-control"
                            rows="2"
                            value={task.notes}
                            onChange={(e) => handleTaskChange(index, 'notes', e.target.value)}
                            placeholder="Additional notes..."
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                ))}

                <div className="d-flex justify-content-end gap-2 mt-4">
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => navigate('/task-sheets')}
                  >
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-success">
                    💾 Update Task Sheet
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default EditTaskSheet;