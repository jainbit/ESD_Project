import React, { useCallback, useEffect, useRef, useState } from 'react';
import { BookOpen, Calendar, Printer, RotateCcw, Search, Users, X } from 'lucide-react';
import { apiRequest } from '../api/client';
import { Navbar } from '../components/Navbar';
import { ErrorAlert } from '../components/ErrorAlert';
import { TimetableGrid } from '../components/TimetableGrid';
import { EnrolledStudentsPanel } from '../components/EnrolledStudentsPanel';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];

export function FacultyDashboard() {
  const [timetable, setTimetable] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [term, setTerm] = useState('');
  const [year, setYear] = useState('');
  const [day, setDay] = useState('');
  const [search, setSearch] = useState('');
  const [viewMode, setViewMode] = useState('grid');

  const [selectedCourseId, setSelectedCourseId] = useState(null);
  const selectedCourseIdRef = useRef(null);
  const [studentsData, setStudentsData] = useState(null);
  const [studentsLoading, setStudentsLoading] = useState(false);
  const [drawerOpen, setDrawerOpen] = useState(false);

  const loadCourseStudents = useCallback(async (courseId, openDrawer = false) => {
    if (!courseId) return;
    selectedCourseIdRef.current = courseId;
    setSelectedCourseId(courseId);
    if (openDrawer) {
      setDrawerOpen(true);
    }
    setStudentsLoading(true);
    setError(null);
    try {
      const data = await apiRequest(`/api/faculty/courses/${courseId}/students`);
      setStudentsData(data);
    } catch (err) {
      setError(err);
      setStudentsData(null);
      setDrawerOpen(false);
    } finally {
      setStudentsLoading(false);
    }
  }, []);

  const fetchTimetable = useCallback(async () => {
    setError(null);
    const params = new URLSearchParams();
    if (term) params.set('term', term);
    if (year) params.set('year', year);
    if (day) params.set('day', day);
    if (search.trim()) params.set('search', search.trim());

    const qs = params.toString();
    try {
      const data = await apiRequest(`/api/faculty/timetable${qs ? `?${qs}` : ''}`);
      setTimetable(data);
      if (data.courses?.length > 0) {
        const currentId = selectedCourseIdRef.current;
        const stillExists = data.courses.some((c) => Number(c.courseId) === Number(currentId));
        if (!currentId || !stillExists) {
          loadCourseStudents(data.courses[0].courseId, false);
        }
      } else {
        selectedCourseIdRef.current = null;
        setSelectedCourseId(null);
        setStudentsData(null);
      }
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [term, year, day, search, loadCourseStudents]);

  useEffect(() => {
    fetchTimetable();
  }, [fetchTimetable]);

  useEffect(() => {
    const onKeyDown = (e) => {
      if (e.key === 'Escape') setDrawerOpen(false);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  const resetFilters = () => {
    setTerm('');
    setYear('');
    setDay('');
    setSearch('');
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="container stack-md">
        {error && <ErrorAlert error={error} onDismiss={() => setError(null)} />}

        {timetable?.faculty && (
          <div className="card faculty-hero-card">
            <div className="faculty-hero-campus" aria-hidden="true" />
            <div className="faculty-hero-inner">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.9rem' }}>
                <div className="faculty-avatar">
                  {(timetable.faculty.firstName?.[0] || '') + (timetable.faculty.lastName?.[0] || '')}
                </div>
                <div>
                  <h1 style={{ margin: 0, fontSize: '1.25rem' }}>
                    {timetable.faculty.title} {timetable.faculty.fullName}
                  </h1>
                  <p style={{ margin: '0.15rem 0 0', color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                    {timetable.faculty.departmentName} · {timetable.faculty.email}
                  </p>
                </div>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', flexWrap: 'wrap' }}>
                <span className="badge badge-faculty">
                  <BookOpen size={13} />
                  {timetable.totalCourses} Courses
                </span>
                <span className="badge badge-spec">
                  <Calendar size={13} />
                  {timetable.totalWeeklySlots} Weekly Sessions
                </span>
                <span className="badge badge-success">
                  <Users size={13} />
                  {timetable.totalEnrolledSeats} Enrolled Seats
                </span>
                <button type="button" className="btn btn-outline btn-sm" onClick={() => window.print()}>
                  <Printer size={14} />
                  Print
                </button>
              </div>
            </div>
          </div>
        )}

        <div className="card" style={{ padding: '1rem 1.25rem' }}>
          <div className="filters-bar" style={{ marginBottom: 0 }}>
            <div className="field-group">
              <label className="field-label" htmlFor="filter-term">Term</label>
              <select
                id="filter-term"
                className="select"
                value={term}
                onChange={(e) => setTerm(e.target.value)}
              >
                <option value="">All Terms</option>
                {(timetable?.availableTerms || []).map((t) => (
                  <option key={t} value={t}>{t}</option>
                ))}
              </select>
            </div>

            <div className="field-group">
              <label className="field-label" htmlFor="filter-year">Year</label>
              <select
                id="filter-year"
                className="select"
                value={year}
                onChange={(e) => setYear(e.target.value)}
              >
                <option value="">All Years</option>
                {(timetable?.availableYears || []).map((y) => (
                  <option key={y} value={y}>{y}</option>
                ))}
              </select>
            </div>

            <div className="field-group">
              <label className="field-label" htmlFor="filter-day">Day</label>
              <select
                id="filter-day"
                className="select"
                value={day}
                onChange={(e) => setDay(e.target.value)}
              >
                <option value="">All Days</option>
                {DAYS.map((d) => (
                  <option key={d} value={d}>{d}</option>
                ))}
              </select>
            </div>

            <div className="field-group grow">
              <label className="field-label" htmlFor="filter-search">Search Course</label>
              <div style={{ position: 'relative' }}>
                <Search
                  size={15}
                  style={{ position: 'absolute', left: 10, top: '50%', transform: 'translateY(-50%)', color: '#64748b' }}
                />
                <input
                  id="filter-search"
                  type="text"
                  className="input"
                  style={{ width: '100%', paddingLeft: '2rem' }}
                  placeholder="Filter by course code or title (e.g. CS511)..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                />
              </div>
            </div>

            <button type="button" className="btn btn-outline" onClick={resetFilters}>
              <RotateCcw size={15} />
              Reset
            </button>
          </div>
        </div>

        {loading ? (
          <div className="card">
            <p style={{ margin: 0, color: 'var(--text-muted)' }}>Loading your faculty timetable...</p>
          </div>
        ) : (
          <TimetableGrid
            courses={timetable?.courses || []}
            slots={timetable?.slots || []}
            selectedCourseId={selectedCourseId}
            onSelectCourse={(courseId) => loadCourseStudents(courseId, true)}
            viewMode={viewMode}
            onViewModeChange={setViewMode}
          />
        )}

        {(timetable?.courses?.length || 0) > 0 && (
          <section className="stack-sm">
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem' }}>
              <h2 className="card-title" style={{ margin: 0 }}>
                <Users size={18} />
                Enrolled Students by Course
              </h2>
              <div className="course-pills" style={{ marginBottom: 0 }}>
                {timetable.courses.map((c) => {
                  const active = Number(selectedCourseId) === Number(c.courseId);
                  return (
                    <button
                      key={c.courseId}
                      type="button"
                      className={`course-pill ${active ? 'active' : ''}`}
                      onClick={() => loadCourseStudents(c.courseId, false)}
                    >
                      <span>{c.courseCode}</span>
                      <span
                        className="badge"
                        style={{
                          background: active ? 'rgba(255,255,255,0.22)' : '#e2e8f0',
                          color: active ? '#fff' : '#334155',
                        }}
                      >
                        {c.enrolledCount}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>

            <EnrolledStudentsPanel
              data={studentsData}
              loading={studentsLoading}
            />
          </section>
        )}
      </main>

      {drawerOpen && (
        <div
          className="drawer-backdrop"
          onClick={() => setDrawerOpen(false)}
          role="dialog"
          aria-modal="true"
          aria-label="Enrolled Students Drawer"
        >
          <div className="drawer-panel" onClick={(e) => e.stopPropagation()}>
            <div className="drawer-topbar">
              <h2 className="card-title" style={{ margin: 0 }}>
                <Users size={18} />
                Course Enrollment Roster
              </h2>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => setDrawerOpen(false)}
              >
                <X size={15} />
                Close
              </button>
            </div>

            <EnrolledStudentsPanel
              data={studentsData}
              loading={studentsLoading}
            />
          </div>
        </div>
      )}
    </div>
  );
}
