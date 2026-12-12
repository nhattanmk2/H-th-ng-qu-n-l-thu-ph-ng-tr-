<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý thuê phòng trọ</title>

    <!-- Bootstrap 5 CSS & Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet"
          crossorigin="anonymous">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
          rel="stylesheet"
          crossorigin="anonymous">

    <!-- Flatpickr Datepicker CSS (hỗ trợ chuẩn định dạng dd-mm-yyyy) -->
    <link href="https://cdn.jsdelivr.net/npm/flatpickr@4.6.13/dist/flatpickr.min.css"
          rel="stylesheet"
          crossorigin="anonymous">

    <!-- Custom Stylesheet -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body data-show-create-modal="${showCreateModal ? 'true' : 'false'}">

<!-- Thanh tiêu đề ứng dụng -->
<header class="app-header py-3 mb-4">
    <div class="container">
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-2">
            <div class="d-flex align-items-center gap-3">
                <div class="app-logo">
                    <i class="bi bi-houses-fill"></i>
                </div>
                <div>
                    <h1 class="h4 mb-0 fw-bold text-white">Hệ thống Quản lý Thuê Phòng Trọ</h1>
                    <p class="mb-0 small text-white-50">Quản lý danh sách thuê trọ, tìm kiếm, tạo mới và xóa dữ liệu</p>
                </div>
            </div>
            <span class="badge rounded-pill text-bg-light px-3 py-2 fw-semibold shadow-sm">
                <i class="bi bi-door-open me-1 text-primary"></i>
                Tổng số: <c:out value="${not empty rooms ? rooms.size() : 0}"/> phòng
            </span>
        </div>
    </div>
</header>

<main class="container pb-5">
    <!-- Thông báo lỗi kết nối CSDL (nếu có) -->
    <c:if test="${not empty dbError}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm d-flex align-items-start gap-2" role="alert">
            <i class="bi bi-exclamation-octagon-fill fs-5 mt-1"></i>
            <div>
                <strong>Lỗi cơ sở dữ liệu:</strong>
                <c:out value="${dbError}"/>
            </div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>

    <!-- Thông báo thành công (Flash message) -->
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success alert-dismissible fade show shadow-sm d-flex align-items-center gap-2" role="alert">
            <i class="bi bi-check-circle-fill fs-5"></i>
            <div><c:out value="${successMessage}"/></div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>

    <!-- Thông báo lỗi nghiệp vụ (Flash message) -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-warning alert-dismissible fade show shadow-sm d-flex align-items-center gap-2" role="alert">
            <i class="bi bi-exclamation-triangle-fill fs-5"></i>
            <div><c:out value="${errorMessage}"/></div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>

    <!-- Thẻ chính: Danh sách phòng trọ -->
    <section class="card main-card border-0 shadow-sm">
        <div class="card-header bg-white border-bottom py-3 px-4">
            <div class="d-flex flex-wrap align-items-center justify-content-between gap-3">
                <h2 class="h5 mb-0 fw-bold text-dark d-flex align-items-center gap-2">
                    <i class="bi bi-list-ul text-primary"></i>
                    Danh sách phòng trọ
                </h2>

                <!-- Thanh tìm kiếm & Nút Tạo mới -->
                <div class="d-flex flex-wrap align-items-center gap-2 toolbar-actions">
                    <form method="get"
                          action="${pageContext.request.contextPath}/rooms"
                          class="search-form d-flex align-items-center gap-2"
                          role="search">
                        <div class="input-group">
                            <span class="input-group-text bg-white border-end-0 text-muted">
                                <i class="bi bi-search"></i>
                            </span>
                            <input type="text"
                                   id="searchKeyword"
                                   name="keyword"
                                   class="form-control border-start-0 ps-0"
                                   placeholder="Tìm mã phòng, tên người thuê, SĐT..."
                                   value="<c:out value='${keyword}'/>"
                                   aria-label="Tìm kiếm phòng trọ">
                            <c:if test="${not empty keyword}">
                                <a href="${pageContext.request.contextPath}/rooms"
                                   class="btn btn-outline-secondary"
                                   title="Xóa từ khóa tìm kiếm">
                                    <i class="bi bi-x-lg"></i>
                                </a>
                            </c:if>
                            <button type="submit" class="btn btn-outline-primary fw-medium">
                                Tìm kiếm
                            </button>
                        </div>
                    </form>

                    <button type="button"
                            id="openCreateModalBtn"
                            class="btn btn-primary fw-medium px-3 d-inline-flex align-items-center gap-1"
                            data-bs-toggle="modal"
                            data-bs-target="#createRoomModal">
                        <i class="bi bi-plus-circle"></i>
                        <span>Tạo mới</span>
                    </button>
                </div>
            </div>

            <c:if test="${not empty keyword}">
                <div class="mt-2 small text-muted">
                    Đang hiển thị kết quả tìm kiếm cho từ khóa:
                    <span class="badge text-bg-primary bg-opacity-10 text-primary fw-semibold px-2 py-1">
                        <c:out value="${keyword}"/>
                    </span>
                    (<c:out value="${rooms.size()}"/> kết quả)
                </div>
            </c:if>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0 rental-table">
                    <thead>
                    <tr>
                        <th scope="col" class="text-center" style="width: 64px;">STT</th>
                        <th scope="col" style="width: 130px;">Mã phòng trọ</th>
                        <th scope="col" style="min-width: 180px;">Tên người thuê trọ</th>
                        <th scope="col" style="width: 140px;">Số điện thoại</th>
                        <th scope="col" style="width: 155px;">Ngày bắt đầu thuê</th>
                        <th scope="col" style="width: 175px;">Hình thức thanh toán</th>
                        <th scope="col" style="min-width: 200px;">Ghi chú</th>
                        <th scope="col" class="text-center" style="width: 64px;">
                            <input type="checkbox"
                                   id="selectAllCheckbox"
                                   class="form-check-input"
                                   title="Chọn tất cả"
                                   aria-label="Chọn tất cả phòng trọ">
                        </th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty rooms}">
                            <tr>
                                <td colspan="8" class="text-center py-5">
                                    <div class="empty-state text-muted">
                                        <i class="bi bi-inbox fs-1 d-block mb-2 opacity-50"></i>
                                        <c:choose>
                                            <c:when test="${not empty keyword}">
                                                <p class="mb-2 fw-medium">
                                                    Không tìm thấy phòng trọ nào khớp với "<c:out value="${keyword}"/>".
                                                </p>
                                                <a href="${pageContext.request.contextPath}/rooms"
                                                   class="btn btn-sm btn-outline-primary">
                                                    Xem toàn bộ danh sách
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <p class="mb-0 fw-medium">Chưa có thông tin thuê phòng trọ nào.</p>
                                                <p class="small mb-0">Nhấn nút <strong>Tạo mới</strong> để thêm thông tin thuê trọ.</p>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="room" items="${rooms}" varStatus="status">
                                <tr>
                                    <td class="text-center text-muted fw-medium">${status.count}</td>
                                    <td>
                                        <span class="room-code-badge">
                                            <c:out value="${room.roomCode}"/>
                                        </span>
                                    </td>
                                    <td class="fw-semibold text-dark">
                                        <c:out value="${room.tenantName}"/>
                                    </td>
                                    <td class="font-monospace">
                                        <c:out value="${room.phoneNumber}"/>
                                    </td>
                                    <td>
                                        <i class="bi bi-calendar3 text-muted me-1 small"></i>
                                        <c:out value="${room.formattedStartDate}"/>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${room.paymentMethodId == 1}">
                                                <span class="payment-badge payment-monthly">
                                                    <c:out value="${room.paymentMethodName}"/>
                                                </span>
                                            </c:when>
                                            <c:when test="${room.paymentMethodId == 2}">
                                                <span class="payment-badge payment-quarterly">
                                                    <c:out value="${room.paymentMethodName}"/>
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="payment-badge payment-yearly">
                                                    <c:out value="${room.paymentMethodName}"/>
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="note-cell">
                                        <c:choose>
                                            <c:when test="${not empty room.note}">
                                                <c:out value="${room.note}"/>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-center">
                                        <input type="checkbox"
                                               class="form-check-input room-checkbox"
                                               value="${room.id}"
                                               data-room-code="<c:out value='${room.roomCode}'/>"
                                               aria-label="Chọn phòng <c:out value='${room.roomCode}'/>">
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Thanh chân bảng: số lượng đã chọn & nút Xóa -->
        <div class="card-footer bg-white border-top py-3 px-4 d-flex flex-wrap align-items-center justify-content-between gap-2">
            <div class="small text-muted" id="selectionSummary">
                Chọn checkbox ở các hàng cần xóa, sau đó nhấn nút <strong>Xóa</strong>.
            </div>
            <button type="button"
                    id="openDeleteModalBtn"
                    class="btn btn-danger fw-medium px-4 d-inline-flex align-items-center gap-1">
                <i class="bi bi-trash3"></i>
                <span>Xóa</span>
            </button>
        </div>
    </section>
</main>

<!-- =========================================================================
     MODAL TẠO MỚI THÔNG TIN THUÊ TRỌ (Hiển thị ngay trên màn hình danh sách)
     ========================================================================= -->
<div class="modal fade"
     id="createRoomModal"
     tabindex="-1"
     aria-labelledby="createRoomModalLabel"
     aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-primary text-white">
                <h3 class="modal-title h5 fw-bold mb-0 d-flex align-items-center gap-2" id="createRoomModalLabel">
                    <i class="bi bi-house-add-fill"></i>
                    <span>Tạo thông tin thuê trọ</span>
                </h3>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>

            <form id="createRoomForm"
                  method="post"
                  action="${pageContext.request.contextPath}/rooms"
                  novalidate>
                <input type="hidden" name="action" value="create">
                <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">

                <div class="modal-body p-4">
                    <div class="row g-3">
                        <!-- Mã phòng trọ (tự động tăng, chỉ xem) -->
                        <div class="col-md-4">
                            <label for="roomCodePreview" class="form-label fw-semibold">Mã phòng trọ</label>
                            <input type="text"
                                   id="roomCodePreview"
                                   class="form-control bg-light text-muted fw-semibold font-monospace"
                                   value="<c:out value='${nextRoomCode}'/>"
                                   disabled
                                   readonly>
                            <div class="form-text">Tự động tăng, người dùng không cần nhập.</div>
                        </div>

                        <!-- Tên người thuê trọ -->
                        <div class="col-md-8">
                            <label for="tenantName" class="form-label fw-semibold">
                                Tên người thuê trọ <span class="text-danger">*</span>
                            </label>
                            <input type="text"
                                   id="tenantName"
                                   name="tenantName"
                                   class="form-control ${not empty errors['tenantName'] ? 'is-invalid' : ''}"
                                   placeholder="Ví dụ: Nguyễn Văn A (5–50 ký tự)"
                                   value="<c:out value='${formTenantName}'/>"
                                   required>
                            <div class="invalid-feedback" id="tenantNameError">
                                <c:out value="${errors['tenantName']}"/>
                            </div>
                        </div>

                        <!-- Số điện thoại -->
                        <div class="col-md-6">
                            <label for="phoneNumber" class="form-label fw-semibold">
                                Số điện thoại <span class="text-danger">*</span>
                            </label>
                            <input type="text"
                                   id="phoneNumber"
                                   name="phoneNumber"
                                   inputmode="numeric"
                                   class="form-control font-monospace ${not empty errors['phoneNumber'] ? 'is-invalid' : ''}"
                                   placeholder="Nhập đúng 10 chữ số (VD: 0912345678)"
                                   value="<c:out value='${formPhoneNumber}'/>"
                                   required>
                            <div class="invalid-feedback" id="phoneNumberError">
                                <c:out value="${errors['phoneNumber']}"/>
                            </div>
                        </div>

                        <!-- Ngày bắt đầu thuê -->
                        <div class="col-md-6">
                            <label for="startDate" class="form-label fw-semibold">
                                Ngày bắt đầu thuê <span class="text-danger">*</span>
                            </label>
                            <div class="input-group has-validation">
                                <input type="text"
                                       id="startDate"
                                       name="startDate"
                                       class="form-control ${not empty errors['startDate'] ? 'is-invalid' : ''}"
                                       placeholder="dd-mm-yyyy"
                                       autocomplete="off"
                                       value="<c:out value='${formStartDate}'/>"
                                       required>
                                <button type="button"
                                        id="startDatePickerBtn"
                                        class="btn btn-outline-secondary"
                                        title="Chọn ngày từ lịch"
                                        aria-label="Mở lịch chọn ngày">
                                    <i class="bi bi-calendar-event"></i>
                                </button>
                                <div class="invalid-feedback" id="startDateError">
                                    <c:out value="${errors['startDate']}"/>
                                </div>
                            </div>
                            <div class="form-text">Định dạng dd-mm-yyyy, không được chọn ngày quá khứ.</div>
                        </div>

                        <!-- Hình thức thanh toán -->
                        <div class="col-12">
                            <label for="paymentMethodId" class="form-label fw-semibold">
                                Hình thức thanh toán <span class="text-danger">*</span>
                            </label>
                            <select id="paymentMethodId"
                                    name="paymentMethodId"
                                    class="form-select ${not empty errors['paymentMethodId'] ? 'is-invalid' : ''}"
                                    required>
                                <option value="">-- Chọn hình thức thanh toán --</option>
                                <c:forEach var="method" items="${paymentMethods}">
                                    <option value="${method.id}"
                                            ${not empty formPaymentMethodId and formPaymentMethodId eq method.id.toString() ? 'selected' : ''}>
                                        <c:out value="${method.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback" id="paymentMethodIdError">
                                <c:out value="${errors['paymentMethodId']}"/>
                            </div>
                        </div>

                        <!-- Ghi chú -->
                        <div class="col-12">
                            <div class="d-flex justify-content-between align-items-center">
                                <label for="note" class="form-label fw-semibold mb-1">Ghi chú</label>
                                <span class="small text-muted" id="noteCharCount">0/200</span>
                            </div>
                            <textarea id="note"
                                      name="note"
                                      rows="3"
                                      class="form-control ${not empty errors['note'] ? 'is-invalid' : ''}"
                                      placeholder="Ví dụ: Phòng cần lắp thêm điều hòa (không bắt buộc, tối đa 200 ký tự)"><c:out value="${formNote}"/></textarea>
                            <div class="invalid-feedback" id="noteError">
                                <c:out value="${errors['note']}"/>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="modal-footer bg-light px-4 py-3">
                    <button type="submit" class="btn btn-primary fw-medium px-4">
                        <i class="bi bi-check2-circle me-1"></i>Tạo mới
                    </button>
                    <button type="button"
                            id="cancelCreateBtn"
                            class="btn btn-outline-secondary fw-medium px-4"
                            data-bs-dismiss="modal">
                        Hủy
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- =========================================================================
     MODAL XÁC NHẬN XÓA (Bootstrap Modal — KHÔNG dùng window.confirm())
     ========================================================================= -->
<div class="modal fade"
     id="deleteConfirmModal"
     tabindex="-1"
     aria-labelledby="deleteConfirmModalLabel"
     aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-danger text-white">
                <h3 class="modal-title h5 fw-bold mb-0 d-flex align-items-center gap-2" id="deleteConfirmModalLabel">
                    <i class="bi bi-exclamation-triangle-fill"></i>
                    <span>Xác nhận</span>
                </h3>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>

            <form id="deleteRoomsForm" method="post" action="${pageContext.request.contextPath}/rooms">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">
                <div id="deleteRoomIdsContainer"></div>

                <div class="modal-body p-4 text-center">
                    <p class="mb-0 fs-6 text-dark">
                        Bạn có muốn xóa thông tin thuê trọ
                        <strong id="deleteRoomCodesText" class="text-danger"></strong>
                        hay không?
                    </p>
                </div>

                <div class="modal-footer justify-content-center gap-2 bg-light py-3">
                    <button type="button"
                            class="btn btn-outline-secondary fw-medium px-4"
                            data-bs-dismiss="modal">
                        Không
                    </button>
                    <button type="submit" class="btn btn-danger fw-medium px-4">
                        Có
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Toast cảnh báo khi nhấn Xóa mà chưa chọn phòng nào -->
<div class="toast-container position-fixed bottom-0 end-0 p-3">
    <div id="selectionWarningToast"
         class="toast align-items-center text-bg-warning border-0 shadow"
         role="alert"
         aria-live="assertive"
         aria-atomic="true">
        <div class="d-flex">
            <div class="toast-body fw-medium">
                <i class="bi bi-info-circle-fill me-1"></i>
                Vui lòng chọn ít nhất một phòng trọ cần xóa.
            </div>
            <button type="button" class="btn-close me-2 m-auto" data-bs-dismiss="toast" aria-label="Đóng"></button>
        </div>
    </div>
</div>

<!-- Bootstrap 5 JS Bundle -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        crossorigin="anonymous"></script>

<!-- Flatpickr Datepicker JS -->
<script src="https://cdn.jsdelivr.net/npm/flatpickr@4.6.13/dist/flatpickr.min.js"
        crossorigin="anonymous"></script>

<!-- Custom Script -->
<script src="${pageContext.request.contextPath}/assets/js/room-management.js"></script>
</body>
</html>
