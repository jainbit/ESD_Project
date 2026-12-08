import React from 'react';
import { ArrowRight, BookOpen, Clock, MapPin, Users, LayoutGrid, Table as TableIcon } from 'lucide-react';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
const COURSE_ACCENTS = ['#004a8f', '#0d9488', '#6366f1', '#d97706', '#7c3aed', '#0284c7'];

function getCourseAccent(courseId) {
  const idx = Math.abs(Number(courseId) || 0) % COURSE_ACCENTS.length;
  return COURSE_ACCENTS[idx];
}

export function TimetableGrid({
  courses = [],
  slots = [],
  selectedCourseId,
  onSelectCourse,
  viewMode,
  onViewModeChange,
}) {
  const slotsByDay = DAYS.reduce((acc, d) => {
    acc[d] = slots.filter((s) => s.day === d);
    return acc;
  }, {});

  return (
    <div className="card">
      <div className="card-header">
        <h2 className="card-title">
          <BookOpen size={18} />
          Teaching Timetable
          <span className="badge badge-neutral" style={{ marginLeft: '0.25rem' }}>
            Select any course to view enrolled students
          </span>
        </h2>

        <div style={{ display: 'flex', gap: '0.4rem' }}>
          <button
            type="button"
            className={`btn btn-sm ${viewMode === 'grid' ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => onViewModeChange('grid')}
          >
            <LayoutGrid size={15} />
            Weekly Grid
          </button>
          <button
            type="button"
            className={`btn btn-sm ${viewMode === 'table' ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => onViewModeChange('table')}
          >
            <TableIcon size={15} />
            Course List
          </button>
        </div>
      </div>

      {courses.length === 0 ? (
        <div className="empty-state">
          <p style={{ fontWeight: 600, marginBottom: '0.25rem' }}>No matching courses found</p>
          <p style={{ fontSize: '0.88rem', margin: 0 }}>
            Try clearing your term, day, or search filters.
          </p>
        </div>
      ) : viewMode === 'grid' ? (
        <div className="timetable-grid">
          {DAYS.map((day) => {
            const daySlots = slotsByDay[day] || [];
            return (
              <div key={day} className="day-column">
                <div className="day-header">
                  <span>{day.slice(0, 3)}</span>
                  <span className="badge badge-neutral">{daySlots.length}</span>
                </div>
                <div className="day-slots">
                  {daySlots.length === 0 ? (
                    <div style={{ color: '#94a3b8', fontSize: '0.8rem', textAlign: 'center', marginTop: '1.5rem' }}>
                      No classes
                    </div>
                  ) : (
                    daySlots.map((slot) => {
                      const isSelected = Number(selectedCourseId) === Number(slot.courseId);
                      return (
                        <button
                          key={slot.scheduleId}
                          type="button"
                          className={`slot-card ${isSelected ? 'selected' : ''}`}
                          style={{ borderLeftColor: getCourseAccent(slot.courseId) }}
                          onClick={() => onSelectCourse(slot.courseId, true)}
                        >
                          <div className="slot-time">
                            <Clock size={12} style={{ verticalAlign: 'middle', marginRight: 4 }} />
                            {slot.time}
                          </div>
                          <div className="slot-code">{slot.courseCode}</div>
                          <div className="slot-name">{slot.courseName}</div>
                          <div className="slot-meta">
                            <span>
                              <MapPin size={12} style={{ verticalAlign: 'middle', marginRight: 4 }} />
                              Room {slot.room} · {slot.building}
                            </span>
                            <span>
                              <Users size={12} style={{ verticalAlign: 'middle', marginRight: 4 }} />
                              {slot.enrolledCount} / {slot.capacity} enrolled
                            </span>
                          </div>
                          {slot.specialisations?.length > 0 && (
                            <div className="slot-chips">
                              {slot.specialisations.map((sp) => (
                                <span key={sp.specialisationId} className="badge badge-spec" title={sp.name}>
                                  {sp.code}: {sp.name}
                                </span>
                              ))}
                            </div>
                          )}
                          <div className="slot-cta">
                            <span>
                              {slot.enrolledCount === 1
                                ? 'View 1 Student'
                                : `View ${slot.enrolledCount} Students`}
                            </span>
                            <ArrowRight size={13} />
                          </div>
                        </button>
                      );
                    })
                  )}
                </div>
              </div>
            );
          })}
        </div>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Course</th>
                <th>Term &amp; Credits</th>
                <th>Specialisation(s)</th>
                <th>Schedule &amp; Room</th>
                <th>Enrolled</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {courses.map((course) => {
                const isSelected = Number(selectedCourseId) === Number(course.courseId);
                return (
                  <tr
                    key={course.courseId}
                    className={`clickable ${isSelected ? 'selected-row' : ''}`}
                    onClick={() => onSelectCourse(course.courseId, true)}
                  >
                    <td>
                      <div style={{ fontWeight: 700 }}>{course.courseCode}</div>
                      <div style={{ color: 'var(--text-muted)', fontSize: '0.84rem' }}>{course.courseName}</div>
                    </td>
                    <td>
                      <div>{course.term} · {course.year}</div>
                      <div style={{ color: 'var(--text-muted)', fontSize: '0.8rem' }}>{course.credits} credits</div>
                    </td>
                    <td>
                      {course.specialisations?.length > 0 ? (
                        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.35rem' }}>
                          {course.specialisations.map((sp) => (
                            <span key={sp.specialisationId} className="badge badge-spec">
                              {sp.code} · {sp.name}
                            </span>
                          ))}
                        </div>
                      ) : (
                        <span className="badge badge-neutral">Core / General</span>
                      )}
                    </td>
                    <td>
                      {course.schedules?.length > 0 ? (
                        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.3rem' }}>
                          {course.schedules.map((s) => (
                            <div key={s.scheduleId} style={{ fontSize: '0.82rem' }}>
                              <strong>{s.day}</strong> {s.time} · Room <strong>{s.room}</strong> ({s.building})
                            </div>
                          ))}
                        </div>
                      ) : (
                        <span className="badge badge-warning">No schedule slots</span>
                      )}
                    </td>
                    <td>
                      <span className="badge badge-success">
                        {course.enrolledCount} / {course.capacity}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className={`btn btn-sm ${isSelected ? 'btn-primary' : 'btn-outline'}`}
                        onClick={(e) => {
                          e.stopPropagation();
                          onSelectCourse(course.courseId, true);
                        }}
                      >
                        View Students
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
