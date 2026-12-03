package com.payroll.dao;

import com.payroll.model.Attendance;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public interface AttendanceDAO {
    boolean saveOrUpdateAttendance(Attendance attendance) throws SQLException;
    boolean saveBatchAttendance(List<Attendance> attendanceList) throws SQLException;
    List<Attendance> getAttendanceByDate(Date date) throws SQLException;
    List<Attendance> getAttendanceByMonth(int month, int year, Integer empId) throws SQLException;
    int countPresentByDate(Date date) throws SQLException;
}
