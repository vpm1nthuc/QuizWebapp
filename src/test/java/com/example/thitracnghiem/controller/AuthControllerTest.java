package com.example.thitracnghiem.controller;

import com.example.thitracnghiem.controller.auth.AuthController;
import com.example.thitracnghiem.controller.gv.AccountController;
import com.example.thitracnghiem.support.ControllerSupport;
import com.example.thitracnghiem.support.SqlAuditContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class AuthControllerTest {

    private JdbcTemplate jdbc;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        ControllerSupport support = new ControllerSupport(jdbc);
        mvc = MockMvcBuilders.standaloneSetup(
                new AuthController(jdbc, support),
                new AccountController(jdbc, support, new SqlAuditContext())
        ).build();
    }

    @Test
    void studentLoginOpensStudentHome() throws Exception {
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenReturn(List.of(Map.of(
                "SUCCESS", true, "ROLE_NAME", "SINHVIEN", "MASV", "SV001 ", "HOTEN", "Sinh Vien")));

        mvc.perform(post("/login").param("role", "SINHVIEN").param("masv", "sv001").param("password", "x"))
                .andExpect(redirectedUrl("/sv/home"))
                .andExpect(request().sessionAttribute("MASV", "SV001"));
    }

    @Test
    void databaseErrorNeverLogsAnyoneIn() throws Exception {
        when(jdbc.queryForList(anyString(), any(Object[].class)))
                .thenThrow(new DataAccessResourceFailureException("chi tiết nội bộ"));

        mvc.perform(post("/login").param("role", "SINHVIEN").param("masv", "SV001").param("password", "123456"))
                .andExpect(view().name("auth/login"))
                .andExpect(request().sessionAttributeDoesNotExist("ROLE_NAME"))
                .andExpect(model().attribute("error", "Hệ thống đăng nhập đang gặp sự cố. Vui lòng thử lại sau."));
        verify(jdbc, times(1)).queryForList(anyString(), any(Object[].class));
    }

    @Test
    void lecturerCannotCreateAccounts() throws Exception {
        mvc.perform(post("/gv/tai-khoan").sessionAttr("ROLE_NAME", "GIANGVIEN")
                        .param("loginname", "a").param("matkhau", "b").param("roleName", "PGV").param("magv", "c"))
                .andExpect(redirectedUrl("/gv/home"));
        verifyNoInteractions(jdbc);
    }
}
