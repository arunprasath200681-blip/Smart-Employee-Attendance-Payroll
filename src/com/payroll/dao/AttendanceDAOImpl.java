package com.payroll.dao;

import com.payroll.model.Attendance;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAOImpl implements AttendanceDAO {

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance att = new Attendance();
        att.setAttendanceId(rs.getInt("attendance_id"));
        att.setEmpId(rs.getInt("emp_id"));
        att.setEmpCode(rs.getString("emp_code"));
        att.setEmpName(rs.getString("full_name"));
        att.setDepartment(rs.getString("department"));
        att.setAttendanceDate(rs.getDate("attendance_date"));
        att.setStatus(rs.getString("status"));
        att.setRemarks(rs.getString("remarks"));
        return att;
    }

    @Override
    public boolean saveOrUpdateAttendance(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO attendance (emp_id, attendance_date, status, remarks) "
                   + "VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attendance.getEmpId());
            ps.setDate(2, attendance.getAttendanceDate());
            ps.setString(3, attendance.getStatus());
            ps.setString(4, attendance.getRemarks());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean saveBatchAttendance(List<Attendance> attendanceList) throws SQLException {
        if (attendanceList == null || attendanceList.isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO attendance (emp_id, attendance_date, status, remarks) "
                   + "VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Attendance att : attendanceList) {
                    ps.setInt(1, att.getEmpId());
                    ps.setDate(2, att.getAttendanceDate());
                    ps.setString(3, att.getStatus());
                    ps.setString(4, att.getRemarks());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<Attendance> getAttendanceByDate(Date date) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.attendance_id, a.emp_id, e.emp_code, e.full_name, e.department, "
                   + "a.attendance_date, a.status, a.remarks "
                   + "FROM attendance a "
                   + "INNER JOIN employee e ON a.emp_id = e.emp_id "
                   + "WHERE a.attendance_date = ? "
                   + "ORDER BY e.emp_code ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Attendance> getAttendanceByMonth(int month, int year, Integer empId) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT a.attendance_id, a.emp_id, e.emp_code, e.full_name, e.department, "
          + "a.attendance_date, a.status, a.remarks "
          + "FROM attendance a "
          + "INNER JOIN employee e ON a.emp_id = e.emp_id "
          + "WHERE MONTH(a.attendance_date) = ? AND YEAR(a.attendance_date) = ?"
        );
        if (empId != null && empId > 0) {
            sql.append(" AND a.emp_id = ?");
        }
        sql.append(" ORDER BY a.attendance_date DESC, e.emp_code ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            if (empId != null && empId > 0) {
                ps.setInt(3, empId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int countPresentByDate(Date date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance WHERE attendance_date = ? AND status IN ('PRESENT', 'HALF_DAY')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}
