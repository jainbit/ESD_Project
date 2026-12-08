import React, { useCallback, useEffect, useState } from 'react';
import {
  BookOpen,
  Calendar,
  CheckCircle2,
  Plus,
  ShieldCheck,
  Trash2,
  UserCheck,
  Users,
} from 'lucide-react';
import { apiRequest } from '../api/client';
import { Navbar } from '../components/Navbar';
import { ErrorAlert } from '../components/ErrorAlert';
import { TimetableGrid } from '../components/TimetableGrid';
import { EnrolledStudentsPanel } from '../components/EnrolledStudentsPanel';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];

export function AdminDashboard() {
  const [activeTab, setActiveTab] = useState('inspect');
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [successMsg, setSuccessMsg] = useState('');

  // Tab 1: Inspect Faculty Timetable
  const [selectedFacultyId, setSelectedFacultyId] = useState('');
  const [facultyTimetable, setFacultyTimetable] = useState(null);
  const [viewMode, setViewMode] = useState('grid');
  const [selectedCourseId, setSelectedCourseId] = useState(null);
  const [studentsData, setStudentsData] = useState(null);
  const [studentsLoading, setStudentsLoading] = useState(false);

  // Tab 2: Forms
  const [scheduleForm, setScheduleForm] = useState({
    courseId: '',
    day: 'MONDAY',
    time: '16:00 - 17:30',
    room: 'R-201',
    building: 'Ramanujan Block',
  });
  const [assignForm, setAssignForm] = useState({ employeeId: '', courseId: '' });
  const [enrollForm, setEnrollForm] = useState({ studentId: '', courseId: '', comments: '' });

  const loadOverview = useCallback(async () => {
    try {
      const data = await apiRequest('/api/admin/overview');
      setOverview(data);
      if (data.faculties?.length) {
        setSelectedFacultyId((prev) => prev || String(data.faculties[0].employeeId));
        setAssignForm((prev) => (prev.employeeId ? prev : { ...prev, employeeId: String(data.faculties[0].employeeId) }));
      }
      if (data.courses?.length) {
        setScheduleForm((prev) => (prev.courseId ? prev : { ...prev, courseId: String(data.courses[0].courseId) }));
        setAssignForm((prev) => (prev.courseId ? prev : { ...prev, courseId: String(data.courses[0].courseId) }));
        setEnrollForm((prev) => (prev.courseId ? prev : { ...prev, courseId: String(data.courses[0].courseId) }));
      }
      if (data.students?.length) {
        setEnrollForm((prev) => (prev.studentId ? prev : { ...prev, studentId: String(data.students[0].studentId) }));
      }
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadOverview();
  }, [loadOverview]);

  const handleSelectCourse = useCallback(async (courseId) => {
    if (!courseId) return;
    setSelectedCourseId(courseId);
    setStudentsLoading(true);
    setError(null);
    try {
      const data = await apiRequest(`/api/admin/courses/${courseId}/students`);
      setStudentsData(data);
    } catch (err) {
      setError(err);
      setStudentsData(null);
    } finally {
      setStudentsLoading(false);
    }
  }, []);

  const loadFacultyTimetable = useCallback(async (empId) => {
    if (!empId) return;
    setError(null);
    try {
      const data = await apiRequest(`/api/admin/faculties/${empId}/timetable`);
      setFacultyTimetable(data);
      if (data.courses?.length > 0) {
        handleSelectCourse(data.courses[0].courseId);
      }
    } catch (err) {
      setError(err);
    }
  }, [handleSelectCourse]);

  useEffect(() => {
    if (selectedFacultyId) {
      setSelectedCourseId(null);
      setStudentsData(null);
      loadFacultyTimetable(selectedFacultyId);
    }
  }, [selectedFacultyId, loadFacultyTimetable]);

  const refreshAll = async () => {
    await loadOverview();
    if (selectedFacultyId) {
      await loadFacultyTimetable(selectedFacultyId);
    }
    if (selectedCourseId) {
      await handleSelectCourse(selectedCourseId);
    }
  };

  const handleCreateSchedule = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccessMsg('');
    try {
      const created = await apiRequest('/api/admin/schedules', {
        method: 'POST',
        body: JSON.stringify({
          courseId: Number(scheduleForm.courseId),
          day: scheduleForm.day,
          time: scheduleForm.time,
          room: scheduleForm.room,
          building: scheduleForm.building,
        }),
      });
      setSuccessMsg(
        `Added schedule slot: ${created.courseCode} on ${created.day} ${created.time} in Room ${created.room}.`
      );
      await refreshAll();
    } catch (err) {
      setError(err);
    }
  };

  const handleDeleteSchedule = async (scheduleId) => {
    setError(null);
    setSuccessMsg('');
    try {
      await apiRequest(`/api/admin/schedules/${scheduleId}`, { method: 'DELETE' });
      setSuccessMsg(`Deleted schedule slot #${scheduleId}.`);
      await refreshAll();
    } catch (err) {
      setError(err);
    }
  };

  const handleAssignFaculty = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccessMsg('');
    try {
      await apiRequest('/api/admin/faculty-courses', {
        method: 'POST',
        body: JSON.stringify({
          employeeId: Number(assignForm.employeeId),
          courseId: Number(assignForm.courseId),
        }),
      });
      setSuccessMsg('Faculty assigned to course successfully.');
      await refreshAll();
    } catch (err) {
      setError(err);
    }
  };

  const handleUnassignFaculty = async () => {
    setError(null);
    setSuccessMsg('');
    try {
      await apiRequest(
        `/api/admin/faculty-courses?employeeId=${assignForm.employeeId}&courseId=${assignForm.courseId}`,
        { method: 'DELETE' }
      );
      setSuccessMsg('Faculty unassigned from course.');
      await refreshAll();
    } catch (err) {
      setError(err);
    }
  };

  const handleEnrollStudent = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccessMsg('');
    try {
      await apiRequest('/api/admin/enrollments', {
        method: 'POST',
        body: JSON.stringify({
          studentId: Number(enrollForm.studentId),
          courseId: Number(enrollForm.courseId),
          comments: enrollForm.comments,
        }),
      });
      setSuccessMsg('Student enrolled in course.');
      await refreshAll();
    } catch (err) {
      setError(err);
    }
  };

  const handleUnenrollStudent = async () => {
    setError(null);
    setSuccessMsg('');
    try {
      await apiRequest(
        `/api/admin/enrollments?studentId=${enrollForm.studentId}&courseId=${enrollForm.courseId}`,
        { method: 'DELETE' }
      );
      setSuccessMsg('Student unenrolled from course.');
      await refreshAll();
    } catch (err) {
      setError(err);
    }
  };

  const handleToggleUser = async (u, nextRole, nextActive) => {
    setError(null);
    setSuccessMsg('');
    try {
      await apiRequest(`/api/admin/users/${u.userId}`, {
        method: 'PATCH',
        body: JSON.stringify({ role: nextRole, active: nextActive }),
      });
      setSuccessMsg(`Updated user ${u.email} (${nextRole}, active=${nextActive}).`);
      await loadOverview();
    } catch (err) {
      setError(err);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="container stack-md">
        {error && <ErrorAlert error={error} onDismiss={() => setError(null)} />}

        {successMsg && (
          <div className="alert alert-success">
            <CheckCircle2 size={18} style={{ flexShrink: 0, marginTop: 2 }} />
            <div style={{ flex: 1, fontWeight: 600 }}>{successMsg}</div>
            <button type="button" className="btn btn-sm btn-outline" onClick={() => setSuccessMsg('')}>
              Dismiss
            </button>
          </div>
        )}

        <div className="grid-stats">
          <div className="stat-card">
            <div>
              <div className="stat-label">Teaching Faculty</div>
              <div className="stat-value">{overview?.totalFaculties ?? '—'}</div>
            </div>
            <div className="stat-icon"><UserCheck size={20} /></div>
          </div>
          <div className="stat-card">
            <div>
              <div className="stat-label">Courses</div>
              <div className="stat-value">{overview?.totalCourses ?? '—'}</div>
            </div>
            <div className="stat-icon"><BookOpen size={20} /></div>
          </div>
          <div className="stat-card">
            <div>
              <div className="stat-label">Schedule Slots</div>
              <div className="stat-value">{overview?.totalScheduleSlots ?? '—'}</div>
            </div>
            <div className="stat-icon"><Calendar size={20} /></div>
          </div>
          <div className="stat-card">
            <div>
              <div className="stat-label">Students</div>
              <div className="stat-value">{overview?.totalStudents ?? '—'}</div>
            </div>
            <div className="stat-icon"><Users size={20} /></div>
          </div>
        </div>

        <div className="tabs">
          <button
            type="button"
            className={`tab-btn ${activeTab === 'inspect' ? 'active' : ''}`}
            onClick={() => setActiveTab('inspect')}
          >
            <Calendar size={16} />
            Inspect Faculty Timetables
          </button>
          <button
            type="button"
            className={`tab-btn ${activeTab === 'manage' ? 'active' : ''}`}
            onClick={() => setActiveTab('manage')}
          >
            <Plus size={16} />
            Manage Schedules &amp; Enrollments
          </button>
          <button
            type="button"
            className={`tab-btn ${activeTab === 'users' ? 'active' : ''}`}
            onClick={() => setActiveTab('users')}
          >
            <ShieldCheck size={16} />
            RBAC Users &amp; Roles
          </button>
        </div>

        {loading ? (
          <div className="card"><p style={{ margin: 0 }}>Loading admin workspace...</p></div>
        ) : activeTab === 'inspect' ? (
          <div className="stack-md">
            <div className="card" style={{ display: 'flex', alignItems: 'flex-end', gap: '1rem', flexWrap: 'wrap' }}>
              <div className="field-group grow" style={{ maxWidth: 420 }}>
                <label className="field-label" htmlFor="admin-faculty-select">Select Faculty Member</label>
                <select
                  id="admin-faculty-select"
                  className="select"
                  value={selectedFacultyId}
                  onChange={(e) => setSelectedFacultyId(e.target.value)}
                >
                  {(overview?.faculties || []).map((f) => (
                    <option key={f.employeeId} value={f.employeeId}>
                      {f.title} {f.fullName} ({f.departmentName})
                    </option>
                  ))}
                </select>
              </div>
              {facultyTimetable?.faculty && (
                <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                  <strong>Email:</strong> {facultyTimetable.faculty.email} ·{' '}
                  <strong>Courses:</strong> {facultyTimetable.totalCourses} ·{' '}
                  <strong>Weekly Slots:</strong> {facultyTimetable.totalWeeklySlots}
                </div>
              )}
            </div>

            <TimetableGrid
              courses={facultyTimetable?.courses || []}
              slots={facultyTimetable?.slots || []}
              selectedCourseId={selectedCourseId}
              onSelectCourse={(courseId) => handleSelectCourse(courseId)}
              viewMode={viewMode}
              onViewModeChange={setViewMode}
            />

            <EnrolledStudentsPanel
              data={studentsData}
              loading={studentsLoading}
              onClose={() => {
                setSelectedCourseId(null);
                setStudentsData(null);
              }}
            />
          </div>
        ) : activeTab === 'manage' ? (
          <div className="stack-md">
            <div className="admin-forms-grid">
              <form className="card stack-sm" onSubmit={handleCreateSchedule}>
                <h3 className="card-title">Add Timetable Schedule Slot</h3>
                <div className="field-group">
                  <label className="field-label">Course</label>
                  <select
                    className="select"
                    value={scheduleForm.courseId}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, courseId: e.target.value })}
                  >
                    {(overview?.courses || []).map((c) => (
                      <option key={c.courseId} value={c.courseId}>
                        {c.courseCode} — {c.courseName}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">Day</label>
                  <select
                    className="select"
                    value={scheduleForm.day}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, day: e.target.value })}
                  >
                    {DAYS.map((d) => (
                      <option key={d} value={d}>{d}</option>
                    ))}
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">Time (HH:MM - HH:MM)</label>
                  <input
                    className="input"
                    value={scheduleForm.time}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, time: e.target.value })}
                    placeholder="09:30 - 11:00"
                    required
                  />
                </div>
                <div style={{ display: 'flex', gap: '0.75rem' }}>
                  <div className="field-group" style={{ flex: 1 }}>
                    <label className="field-label">Room</label>
                    <input
                      className="input"
                      value={scheduleForm.room}
                      onChange={(e) => setScheduleForm({ ...scheduleForm, room: e.target.value })}
                      required
                    />
                  </div>
                  <div className="field-group" style={{ flex: 1 }}>
                    <label className="field-label">Building</label>
                    <input
                      className="input"
                      value={scheduleForm.building}
                      onChange={(e) => setScheduleForm({ ...scheduleForm, building: e.target.value })}
                      required
                    />
                  </div>
                </div>
                <button type="submit" className="btn btn-primary">Add Schedule Slot</button>
              </form>

              <form className="card stack-sm" onSubmit={handleAssignFaculty}>
                <h3 className="card-title">Assign / Unassign Faculty</h3>
                <div className="field-group">
                  <label className="field-label">Faculty</label>
                  <select
                    className="select"
                    value={assignForm.employeeId}
                    onChange={(e) => setAssignForm({ ...assignForm, employeeId: e.target.value })}
                  >
                    {(overview?.faculties || []).map((f) => (
                      <option key={f.employeeId} value={f.employeeId}>
                        {f.fullName} ({f.departmentName})
                      </option>
                    ))}
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">Course</label>
                  <select
                    className="select"
                    value={assignForm.courseId}
                    onChange={(e) => setAssignForm({ ...assignForm, courseId: e.target.value })}
                  >
                    {(overview?.courses || []).map((c) => (
                      <option key={c.courseId} value={c.courseId}>
                        {c.courseCode} — {c.courseName}
                      </option>
                    ))}
                  </select>
                </div>
                <div style={{ display: 'flex', gap: '0.5rem', marginTop: 'auto' }}>
                  <button type="submit" className="btn btn-primary" style={{ flex: 1 }}>Assign Faculty</button>
                  <button type="button" className="btn btn-danger-outline" onClick={handleUnassignFaculty}>
                    Unassign
                  </button>
                </div>
              </form>

              <form className="card stack-sm" onSubmit={handleEnrollStudent}>
                <h3 className="card-title">Enroll / Unenroll Student</h3>
                <div className="field-group">
                  <label className="field-label">Student</label>
                  <select
                    className="select"
                    value={enrollForm.studentId}
                    onChange={(e) => setEnrollForm({ ...enrollForm, studentId: e.target.value })}
                  >
                    {(overview?.students || []).map((s) => (
                      <option key={s.studentId} value={s.studentId}>
                        {s.rollNumber} — {s.fullName}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">Course</label>
                  <select
                    className="select"
                    value={enrollForm.courseId}
                    onChange={(e) => setEnrollForm({ ...enrollForm, courseId: e.target.value })}
                  >
                    {(overview?.courses || []).map((c) => (
                      <option key={c.courseId} value={c.courseId}>
                        {c.courseCode} ({c.enrolledCount}/{c.capacity})
                      </option>
                    ))}
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">Comments (optional)</label>
                  <input
                    className="input"
                    value={enrollForm.comments}
                    onChange={(e) => setEnrollForm({ ...enrollForm, comments: e.target.value })}
                    placeholder="Core / Elective"
                  />
                </div>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="submit" className="btn btn-primary" style={{ flex: 1 }}>Enroll Student</button>
                  <button type="button" className="btn btn-danger-outline" onClick={handleUnenrollStudent}>
                    Unenroll
                  </button>
                </div>
              </form>
            </div>

            {facultyTimetable?.slots?.length > 0 && (
              <div className="card">
                <h3 className="card-title" style={{ marginBottom: '0.85rem' }}>
                  Current Schedule Slots for {facultyTimetable.faculty.fullName}
                </h3>
                <div className="table-wrap">
                  <table className="table">
                    <thead>
                      <tr>
                        <th>Course</th>
                        <th>Day</th>
                        <th>Time</th>
                        <th>Room &amp; Building</th>
                        <th>Delete</th>
                      </tr>
                    </thead>
                    <tbody>
                      {facultyTimetable.slots.map((s) => (
                        <tr key={s.scheduleId}>
                          <td><strong>{s.courseCode}</strong> · {s.courseName}</td>
                          <td>{s.day}</td>
                          <td>{s.time}</td>
                          <td>Room {s.room} ({s.building})</td>
                          <td>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger-outline"
                              onClick={() => handleDeleteSchedule(s.scheduleId)}
                            >
                              <Trash2 size={14} />
                              Remove
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </div>
        ) : (
          <div className="card">
            <h3 className="card-title" style={{ marginBottom: '0.85rem' }}>
              Google OAuth Accounts &amp; RBAC Roles
            </h3>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Full Name</th>
                    <th>Google Email</th>
                    <th>Role</th>
                    <th>Linked Employee</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {(overview?.users || []).map((u) => (
                    <tr key={u.userId}>
                      <td>#{u.userId}</td>
                      <td style={{ fontWeight: 600 }}>{u.fullName}</td>
                      <td>{u.email}</td>
                      <td>
                        <span className={`badge ${u.role === 'ADMIN' ? 'badge-admin' : 'badge-faculty'}`}>
                          {u.role}
                        </span>
                      </td>
                      <td>{u.employeeId ? `Employee #${u.employeeId} (${u.departmentName})` : '—'}</td>
                      <td>
                        <span className={`badge ${u.active ? 'badge-success' : 'badge-danger'}`}>
                          {u.active ? 'ACTIVE' : 'INACTIVE'}
                        </span>
                      </td>
                      <td style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                        <button
                          type="button"
                          className="btn btn-sm btn-outline"
                          onClick={() => handleToggleUser(u, u.role === 'ADMIN' ? 'FACULTY' : 'ADMIN', u.active)}
                        >
                          Switch to {u.role === 'ADMIN' ? 'FACULTY' : 'ADMIN'}
                        </button>
                        <button
                          type="button"
                          className={`btn btn-sm ${u.active ? 'btn-danger-outline' : 'btn-outline'}`}
                          onClick={() => handleToggleUser(u, u.role, !u.active)}
                        >
                          {u.active ? 'Deactivate' : 'Activate'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
