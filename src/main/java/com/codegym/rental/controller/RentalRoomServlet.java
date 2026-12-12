package com.codegym.rental.controller;

import com.codegym.rental.model.PaymentMethod;
import com.codegym.rental.model.RentalRoom;
import com.codegym.rental.service.IPaymentMethodService;
import com.codegym.rental.service.IRentalRoomService;
import com.codegym.rental.service.PaymentMethodServiceImpl;
import com.codegym.rental.service.RentalRoomServiceImpl;
import com.codegym.rental.validator.RentalRoomValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller chính điều phối toàn bộ thao tác Quản lý thuê phòng trọ:
 * hiển thị danh sách, tìm kiếm tương đối, tạo mới và xóa một/nhiều hàng.
 */
@WebServlet(name = "RentalRoomServlet", urlPatterns = {"/rooms"})
public class RentalRoomServlet extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/room-list.jsp";
    private static final String FLASH_SUCCESS = "flashSuccess";
    private static final String FLASH_ERROR = "flashError";

    private transient IRentalRoomService rentalRoomService;
    private transient IPaymentMethodService paymentMethodService;
    private transient RentalRoomValidator validator;

    @Override
    public void init() {
        this.rentalRoomService = new RentalRoomServiceImpl();
        this.paymentMethodService = new PaymentMethodServiceImpl();
        this.validator = new RentalRoomValidator();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        transferFlashMessages(req);
        String keyword = trimToEmpty(req.getParameter("keyword"));
        populateListAttributes(req, keyword);
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = trimToEmpty(req.getParameter("action"));
        switch (action) {
            case "create" -> handleCreate(req, resp);
            case "delete" -> handleDelete(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/rooms");
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String tenantName = req.getParameter("tenantName");
        String phoneNumber = req.getParameter("phoneNumber");
        String startDate = req.getParameter("startDate");
        String paymentMethodId = req.getParameter("paymentMethodId");
        String note = req.getParameter("note");
        String keyword = trimToEmpty(req.getParameter("keyword"));

        RentalRoomValidator.ValidationResult validationResult = validator.validate(
                tenantName,
                phoneNumber,
                startDate,
                paymentMethodId,
                note,
                this::paymentMethodExistsSafely
        );

        if (!validationResult.isValid()) {
            req.setAttribute("errors", validationResult.getErrors());
            req.setAttribute("formTenantName", tenantName != null ? tenantName : "");
            req.setAttribute("formPhoneNumber", phoneNumber != null ? phoneNumber : "");
            req.setAttribute("formStartDate", startDate != null ? startDate : "");
            req.setAttribute("formPaymentMethodId", paymentMethodId != null ? paymentMethodId : "");
            req.setAttribute("formNote", note != null ? note : "");
            req.setAttribute("showCreateModal", Boolean.TRUE);
            populateListAttributes(req, keyword);
            req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
            return;
        }

        try {
            RentalRoom room = validationResult.getValidRoom();
            rentalRoomService.create(room);
            req.getSession().setAttribute(
                    FLASH_SUCCESS,
                    "Đã tạo mới thông tin thuê trọ " + room.getRoomCode() + " thành công!"
            );
            resp.sendRedirect(req.getContextPath() + "/rooms");
        } catch (SQLException ex) {
            log("Lỗi khi thêm mới thông tin thuê phòng trọ", ex);
            req.setAttribute("dbError", "Không thể thêm mới vào cơ sở dữ liệu: " + ex.getMessage());
            req.setAttribute("formTenantName", tenantName != null ? tenantName : "");
            req.setAttribute("formPhoneNumber", phoneNumber != null ? phoneNumber : "");
            req.setAttribute("formStartDate", startDate != null ? startDate : "");
            req.setAttribute("formPaymentMethodId", paymentMethodId != null ? paymentMethodId : "");
            req.setAttribute("formNote", note != null ? note : "");
            req.setAttribute("showCreateModal", Boolean.TRUE);
            populateListAttributes(req, keyword);
            req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
        }
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String[] rawIds = req.getParameterValues("roomIds");
        String keyword = trimToEmpty(req.getParameter("keyword"));
        List<Integer> ids = parsePositiveIds(rawIds);

        HttpSession session = req.getSession();
        if (ids.isEmpty()) {
            session.setAttribute(FLASH_ERROR, "Vui lòng chọn ít nhất một phòng trọ cần xóa.");
            resp.sendRedirect(buildRedirectUrl(req.getContextPath(), keyword));
            return;
        }

        try {
            int deletedCount = rentalRoomService.deleteByIds(ids);
            if (deletedCount > 0) {
                session.setAttribute(
                        FLASH_SUCCESS,
                        "Đã xóa thành công " + deletedCount + " thông tin thuê phòng trọ."
                );
            } else {
                session.setAttribute(FLASH_ERROR, "Không tìm thấy thông tin thuê phòng trọ để xóa.");
            }
        } catch (SQLException ex) {
            log("Lỗi khi xóa thông tin thuê phòng trọ", ex);
            session.setAttribute(FLASH_ERROR, "Không thể xóa dữ liệu trong cơ sở dữ liệu: " + ex.getMessage());
        }

        resp.sendRedirect(buildRedirectUrl(req.getContextPath(), keyword));
    }

    private void populateListAttributes(HttpServletRequest req, String keyword) {
        req.setAttribute("keyword", keyword);
        try {
            List<RentalRoom> rooms = keyword.isEmpty()
                    ? rentalRoomService.findAll()
                    : rentalRoomService.search(keyword);
            List<PaymentMethod> paymentMethods = paymentMethodService.findAll();
            String nextRoomCode = rentalRoomService.getNextRoomCode();

            req.setAttribute("rooms", rooms);
            req.setAttribute("paymentMethods", paymentMethods);
            req.setAttribute("nextRoomCode", nextRoomCode);
        } catch (SQLException ex) {
            log("Lỗi khi tải danh sách phòng trọ từ cơ sở dữ liệu", ex);
            req.setAttribute("rooms", Collections.emptyList());
            req.setAttribute("paymentMethods", Collections.emptyList());
            req.setAttribute("nextRoomCode", "PT-001");
            if (req.getAttribute("dbError") == null) {
                req.setAttribute(
                        "dbError",
                        "Không thể kết nối cơ sở dữ liệu MySQL. Hãy đảm bảo MySQL Server 8.0 đang chạy, "
                                + "đã chạy file sql/init_database.sql và cấu hình đúng trong db.properties. "
                                + "Chi tiết: " + ex.getMessage()
                );
            }
        }
    }

    private boolean paymentMethodExistsSafely(int id) {
        try {
            return paymentMethodService.existsById(id);
        } catch (SQLException ex) {
            log("Lỗi kiểm tra hình thức thanh toán id=" + id, ex);
            return false;
        }
    }

    private void transferFlashMessages(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute(FLASH_SUCCESS);
        if (success != null) {
            req.setAttribute("successMessage", success);
            session.removeAttribute(FLASH_SUCCESS);
        }
        Object error = session.getAttribute(FLASH_ERROR);
        if (error != null) {
            req.setAttribute("errorMessage", error);
            session.removeAttribute(FLASH_ERROR);
        }
    }

    private List<Integer> parsePositiveIds(String[] rawIds) {
        if (rawIds == null || rawIds.length == 0) {
            return Collections.emptyList();
        }
        Set<Integer> uniqueIds = new LinkedHashSet<>();
        for (String raw : rawIds) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            try {
                int parsed = Integer.parseInt(raw.trim());
                if (parsed > 0) {
                    uniqueIds.add(parsed);
                }
            } catch (NumberFormatException ignored) {
                // Bỏ qua giá trị ID không hợp lệ
            }
        }
        return new ArrayList<>(uniqueIds);
    }

    private String buildRedirectUrl(String contextPath, String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return contextPath + "/rooms";
        }
        return contextPath + "/rooms?keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8);
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
