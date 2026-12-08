import React, { useEffect, useMemo, useState } from 'react';
import { Download, Mail, MapPin, Search, Users, X } from 'lucide-react';

export function EnrolledStudentsPanel({ data, loading, onClose }) {
  const [studentQuery, setStudentQuery] = useState('');

  useEffect(() => {
    setStudentQuery('');
  }, [data?.course?.courseId]);

  const filteredStudents = useMemo(() => {
    if (!data?.students) return [];
    const q = studentQuery.trim().toLowerCase();
    if (!q) return data.students;
    return data.students.filter(
      (s) =>
        s.rollNumber.toLowerCase().includes(q) ||
        s.fullName.toLowerCase().includes(q) ||
        s.email.toLowerCase().includes(q) ||
        (s.domainProgram && s.domainProgram.toLowerCase().includes(q)) ||
        (s.specialisationName && s.specialisationName.toLowerCase().includes(q))
    );
  }, [data, studentQuery]);

  const exportCsv = () => {
    if (!data?.students?.length) return;
    const headers = ['Roll Number', 'Full Name', 'Email', 'Program', 'Batch', 'Specialisation', 'CGPA', 'Total Credits', 'Comments'];
    const rows = filteredStudents.map((s) => [
      s.rollNumber,
      s.fullName,
      s.email,
      s.domainProgram || '',
      s.domainBatch || '',
      s.specialisationName ? `${s.specialisationCode} - ${s.specialisationName}` : '',
      s.cgpa ?? '',
      s.totalCredits ?? '',
      s.comments || '',
    ]);
    const csv = [headers, ...rows]
      .map((row) => row.map((v) => `"${String(v).replace(/"/g, '""')}"`).join(','))
      .join('\n');

    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `${data.course.courseCode}_enrolled_students.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };

  if (loading && !data) {
    return (
      <div className="card">
        <p style={{ margin: 0, color: 'var(--text-muted)' }}>Loading enrolled students...</p>
      </div>
    );
  }

  if (!data) {
    return (
      <div className="card">
        <div className="empty-state">
          <Users size={28} style={{ marginBottom: '0.5rem', opacity: 0.6 }} />
          <p style={{ fontWeight: 600, margin: '0 0 0.25rem' }}>No course selected</p>
          <p style={{ fontSize: '0.88rem', margin: 0 }}>
            Select any course card in the timetable above to inspect its enrolled students.
          </p>
        </div>
      </div>
    );
  }

  const { course, enrolledCount } = data;

  return (
    <div className="card" style={{ opacity: loading ? 0.65 : 1, transition: 'opacity 0.15s ease' }}>
      <div className="card-header">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
            <h2 className="card-title" style={{ margin: 0 }}>
              <Users size={18} />
              {course.courseCode} — {course.courseName}
            </h2>
            <span className="badge badge-success">
              {enrolledCount} / {course.capacity} Students
            </span>
            {course.specialisations?.map((sp) => (
              <span key={sp.specialisationId} className="badge badge-spec">
                {sp.code}: {sp.name}
              </span>
            ))}
          </div>
          {course.description && (
            <p style={{ margin: '0.35rem 0 0', fontSize: '0.86rem', color: 'var(--text-muted)' }}>
              {course.description}
            </p>
          )}
          {course.schedules?.length > 0 && (
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginTop: '0.5rem' }}>
              {course.schedules.map((s) => (
                <span key={s.scheduleId} className="badge badge-neutral">
                  <MapPin size={12} />
                  {s.day} {s.time} · Room {s.room} ({s.building})
                </span>
              ))}
            </div>
          )}
        </div>

        <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={!filteredStudents.length}
            onClick={exportCsv}
          >
            <Download size={14} />
            Export CSV
          </button>
          {onClose && (
            <button type="button" className="btn btn-outline btn-sm" onClick={onClose}>
              <X size={14} />
              Clear
            </button>
          )}
        </div>
      </div>

      <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center', marginBottom: '0.9rem' }}>
        <div style={{ position: 'relative', flex: 1, maxWidth: 360 }}>
          <Search
            size={15}
            style={{ position: 'absolute', left: 10, top: '50%', transform: 'translateY(-50%)', color: '#64748b' }}
          />
          <input
            type="text"
            className="input"
            style={{ width: '100%', paddingLeft: '2rem' }}
            placeholder="Search enrolled students by roll no, name, or email..."
            value={studentQuery}
            onChange={(e) => setStudentQuery(e.target.value)}
          />
        </div>
        <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
          Showing {filteredStudents.length} of {enrolledCount}
        </span>
      </div>

      {filteredStudents.length === 0 ? (
        <div className="empty-state">
          <p style={{ fontWeight: 600, marginBottom: '0.25rem' }}>
            {enrolledCount === 0
              ? 'No students are currently enrolled in this course.'
              : 'No enrolled students match your search query.'}
          </p>
        </div>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Roll Number</th>
                <th>Student Name</th>
                <th>Email</th>
                <th>Domain / Batch</th>
                <th>Specialisation</th>
                <th>CGPA</th>
                <th>Credits</th>
                <th>Comments</th>
              </tr>
            </thead>
            <tbody>
              {filteredStudents.map((st) => (
                <tr key={st.studentId}>
                  <td style={{ fontWeight: 700 }}>{st.rollNumber}</td>
                  <td>{st.fullName}</td>
                  <td>
                    <a href={`mailto:${st.email}`} style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                      <Mail size={13} />
                      {st.email}
                    </a>
                  </td>
                  <td>
                    <div>{st.domainProgram}</div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                      {st.domainBatch} · Grad {st.graduationYear}
                    </div>
                  </td>
                  <td>
                    {st.specialisationCode ? (
                      <span className="badge badge-spec">
                        {st.specialisationCode} · {st.specialisationName}
                      </span>
                    ) : (
                      <span className="badge badge-neutral">Not declared</span>
                    )}
                  </td>
                  <td>{st.cgpa ?? '—'}</td>
                  <td>{st.totalCredits}</td>
                  <td style={{ color: 'var(--text-muted)', fontSize: '0.83rem' }}>
                    {st.comments || '—'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
