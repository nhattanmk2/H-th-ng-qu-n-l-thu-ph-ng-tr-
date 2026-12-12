(function () {
    "use strict";

    const TENANT_NAME_REGEX = /^[\p{L} ]+$/u;
    const DIGITS_ONLY_REGEX = /^\d+$/;
    const DATE_REGEX = /^(\d{2})-(\d{2})-(\d{4})$/;
    let flatpickrInstance = null;

    const VIETNAMESE_FLATPICKR_LOCALE = {
        weekdays: {
            shorthand: ["CN", "T2", "T3", "T4", "T5", "T6", "T7"],
            longhand: ["Chủ nhật", "Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy"]
        },
        months: {
            shorthand: ["Th1", "Th2", "Th3", "Th4", "Th5", "Th6", "Th7", "Th8", "Th9", "Th10", "Th11", "Th12"],
            longhand: [
                "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
                "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
            ]
        },
        firstDayOfWeek: 1,
        rangeSeparator: " đến "
    };

    document.addEventListener("DOMContentLoaded", function () {
        initDatePicker();
        initCheckboxSelection();
        initDeleteModal();
        initCreateForm();
        autoOpenCreateModalIfNeeded();
    });

    function initDatePicker() {
        const startDateInput = document.getElementById("startDate");
        const pickerBtn = document.getElementById("startDatePickerBtn");
        if (!startDateInput) {
            return;
        }

        if (typeof window.flatpickr === "function") {
            flatpickrInstance = window.flatpickr(startDateInput, {
                dateFormat: "d-m-Y",
                minDate: "today",
                allowInput: true,
                disableMobile: true,
                locale: VIETNAMESE_FLATPICKR_LOCALE,
                onChange: function () {
                    validateStartDateField();
                }
            });

            if (pickerBtn) {
                pickerBtn.addEventListener("click", function () {
                    flatpickrInstance.open();
                });
            }
        } else if (pickerBtn) {
            pickerBtn.addEventListener("click", function () {
                startDateInput.focus();
            });
        }
    }

    function initCheckboxSelection() {
        const selectAll = document.getElementById("selectAllCheckbox");
        const checkboxes = Array.from(document.querySelectorAll(".room-checkbox"));
        const summaryEl = document.getElementById("selectionSummary");

        if (!selectAll) {
            return;
        }

        if (checkboxes.length === 0) {
            selectAll.disabled = true;
            return;
        }

        function syncSelectionUI() {
            let checkedCount = 0;
            checkboxes.forEach(function (cb) {
                const row = cb.closest("tr");
                if (cb.checked) {
                    checkedCount += 1;
                    if (row) {
                        row.classList.add("row-selected");
                    }
                } else if (row) {
                    row.classList.remove("row-selected");
                }
            });

            selectAll.checked = checkedCount === checkboxes.length;
            selectAll.indeterminate = checkedCount > 0 && checkedCount < checkboxes.length;

            if (summaryEl) {
                if (checkedCount > 0) {
                    summaryEl.innerHTML =
                        "Đã chọn <strong class=\"text-primary\">" + checkedCount + "</strong> phòng trọ.";
                } else {
                    summaryEl.innerHTML =
                        "Chọn checkbox ở các hàng cần xóa, sau đó nhấn nút <strong>Xóa</strong>.";
                }
            }
        }

        selectAll.addEventListener("change", function () {
            checkboxes.forEach(function (cb) {
                cb.checked = selectAll.checked;
            });
            syncSelectionUI();
        });

        checkboxes.forEach(function (cb) {
            cb.addEventListener("change", syncSelectionUI);
        });

        syncSelectionUI();
    }

    function initDeleteModal() {
        const openDeleteBtn = document.getElementById("openDeleteModalBtn");
        const deleteModalEl = document.getElementById("deleteConfirmModal");
        const roomCodesTextEl = document.getElementById("deleteRoomCodesText");
        const idsContainerEl = document.getElementById("deleteRoomIdsContainer");
        const warningToastEl = document.getElementById("selectionWarningToast");

        if (!openDeleteBtn || !deleteModalEl || !roomCodesTextEl || !idsContainerEl) {
            return;
        }

        openDeleteBtn.addEventListener("click", function () {
            const selectedCheckboxes = Array.from(document.querySelectorAll(".room-checkbox:checked"));

            if (selectedCheckboxes.length === 0) {
                if (warningToastEl && window.bootstrap && window.bootstrap.Toast) {
                    window.bootstrap.Toast.getOrCreateInstance(warningToastEl, { delay: 3000 }).show();
                }
                return;
            }

            const selectedCodes = [];
            idsContainerEl.innerHTML = "";

            selectedCheckboxes.forEach(function (cb) {
                const code = cb.getAttribute("data-room-code") || ("PT-" + cb.value.padStart(3, "0"));
                selectedCodes.push(code);

                const hiddenInput = document.createElement("input");
                hiddenInput.type = "hidden";
                hiddenInput.name = "roomIds";
                hiddenInput.value = cb.value;
                idsContainerEl.appendChild(hiddenInput);
            });

            roomCodesTextEl.textContent = selectedCodes.join(", ");
            window.bootstrap.Modal.getOrCreateInstance(deleteModalEl).show();
        });
    }

    function initCreateForm() {
        const form = document.getElementById("createRoomForm");
        const tenantNameInput = document.getElementById("tenantName");
        const phoneNumberInput = document.getElementById("phoneNumber");
        const startDateInput = document.getElementById("startDate");
        const paymentMethodSelect = document.getElementById("paymentMethodId");
        const noteInput = document.getElementById("note");
        const noteCharCountEl = document.getElementById("noteCharCount");
        const openCreateBtn = document.getElementById("openCreateModalBtn");
        const cancelCreateBtn = document.getElementById("cancelCreateBtn");

        if (!form) {
            return;
        }

        function updateNoteCounter() {
            if (!noteInput || !noteCharCountEl) {
                return;
            }
            const len = noteInput.value.length;
            noteCharCountEl.textContent = len + "/200";
            noteCharCountEl.classList.toggle("text-danger", len > 200);
        }

        function resetFormAndErrors() {
            form.reset();
            if (flatpickrInstance) {
                flatpickrInstance.clear();
            }
            [tenantNameInput, phoneNumberInput, startDateInput, paymentMethodSelect, noteInput].forEach(function (el) {
                if (!el) {
                    return;
                }
                el.value = "";
                el.classList.remove("is-invalid");
            });
            ["tenantNameError", "phoneNumberError", "startDateError", "paymentMethodIdError", "noteError"].forEach(function (id) {
                const errEl = document.getElementById(id);
                if (errEl) {
                    errEl.textContent = "";
                }
            });
            updateNoteCounter();
        }

        if (openCreateBtn) {
            openCreateBtn.addEventListener("click", function () {
                resetFormAndErrors();
            });
        }

        if (cancelCreateBtn) {
            cancelCreateBtn.addEventListener("click", function () {
                resetFormAndErrors();
            });
        }

        if (tenantNameInput) {
            tenantNameInput.addEventListener("input", validateTenantNameField);
        }
        if (phoneNumberInput) {
            phoneNumberInput.addEventListener("input", validatePhoneNumberField);
        }
        if (startDateInput) {
            startDateInput.addEventListener("blur", validateStartDateField);
            startDateInput.addEventListener("input", function () {
                if (startDateInput.classList.contains("is-invalid")) {
                    validateStartDateField();
                }
            });
        }
        if (paymentMethodSelect) {
            paymentMethodSelect.addEventListener("change", validatePaymentMethodField);
        }
        if (noteInput) {
            noteInput.addEventListener("input", function () {
                updateNoteCounter();
                validateNoteField();
            });
            updateNoteCounter();
        }

        form.addEventListener("submit", function (event) {
            const isValid =
                validateTenantNameField() &
                validatePhoneNumberField() &
                validateStartDateField() &
                validatePaymentMethodField() &
                validateNoteField();

            if (!isValid) {
                event.preventDefault();
                event.stopPropagation();
                const firstInvalid = form.querySelector(".is-invalid");
                if (firstInvalid) {
                    firstInvalid.focus();
                }
            }
        });
    }

    function autoOpenCreateModalIfNeeded() {
        const shouldOpen = document.body.getAttribute("data-show-create-modal") === "true";
        const createModalEl = document.getElementById("createRoomModal");
        if (shouldOpen && createModalEl && window.bootstrap && window.bootstrap.Modal) {
            window.bootstrap.Modal.getOrCreateInstance(createModalEl).show();
        }
    }

    function setFieldError(inputEl, errorElId, message) {
        const errorEl = document.getElementById(errorElId);
        if (!inputEl) {
            return false;
        }
        if (message) {
            inputEl.classList.add("is-invalid");
            if (errorEl) {
                errorEl.textContent = message;
            }
            return false;
        }
        inputEl.classList.remove("is-invalid");
        if (errorEl) {
            errorEl.textContent = "";
        }
        return true;
    }

    function validateTenantNameField() {
        const input = document.getElementById("tenantName");
        if (!input) {
            return true;
        }
        const value = input.value.trim().normalize("NFC");
        if (!value) {
            return setFieldError(input, "tenantNameError", "Tên người thuê trọ không được để trống.");
        }
        if (!TENANT_NAME_REGEX.test(value)) {
            return setFieldError(input, "tenantNameError", "Tên người thuê trọ không được chứa ký tự số và ký tự đặc biệt.");
        }
        if (value.length < 5 || value.length > 50) {
            return setFieldError(input, "tenantNameError", "Tên người thuê trọ phải có độ dài từ 5 đến 50 ký tự.");
        }
        return setFieldError(input, "tenantNameError", "");
    }

    function validatePhoneNumberField() {
        const input = document.getElementById("phoneNumber");
        if (!input) {
            return true;
        }
        const value = input.value.trim();
        if (!value) {
            return setFieldError(input, "phoneNumberError", "Số điện thoại không được để trống.");
        }
        if (!DIGITS_ONLY_REGEX.test(value)) {
            return setFieldError(input, "phoneNumberError", "Số điện thoại chỉ được chứa các ký tự số.");
        }
        if (value.length !== 10) {
            return setFieldError(input, "phoneNumberError", "Số điện thoại phải có đúng 10 ký tự số.");
        }
        return setFieldError(input, "phoneNumberError", "");
    }

    function validateStartDateField() {
        const input = document.getElementById("startDate");
        if (!input) {
            return true;
        }
        const value = input.value.trim();
        if (!value) {
            return setFieldError(input, "startDateError", "Ngày bắt đầu thuê không được để trống.");
        }
        const match = DATE_REGEX.exec(value);
        if (!match) {
            return setFieldError(input, "startDateError", "Ngày bắt đầu thuê phải đúng định dạng dd-mm-yyyy.");
        }

        const day = Number(match[1]);
        const month = Number(match[2]);
        const year = Number(match[3]);
        const parsed = new Date(year, month - 1, day);

        const isRealDate =
            parsed.getFullYear() === year &&
            parsed.getMonth() === month - 1 &&
            parsed.getDate() === day;

        if (!isRealDate) {
            return setFieldError(input, "startDateError", "Ngày bắt đầu thuê không hợp lệ (định dạng dd-mm-yyyy).");
        }

        const today = new Date();
        today.setHours(0, 0, 0, 0);
        parsed.setHours(0, 0, 0, 0);

        if (parsed < today) {
            return setFieldError(input, "startDateError", "Ngày bắt đầu thuê không được là ngày trong quá khứ.");
        }
        return setFieldError(input, "startDateError", "");
    }

    function validatePaymentMethodField() {
        const select = document.getElementById("paymentMethodId");
        if (!select) {
            return true;
        }
        if (!select.value.trim()) {
            return setFieldError(select, "paymentMethodIdError", "Vui lòng chọn hình thức thanh toán.");
        }
        return setFieldError(select, "paymentMethodIdError", "");
    }

    function validateNoteField() {
        const textarea = document.getElementById("note");
        if (!textarea) {
            return true;
        }
        if (textarea.value.length > 200) {
            return setFieldError(textarea, "noteError", "Ghi chú không được vượt quá 200 ký tự.");
        }
        return setFieldError(textarea, "noteError", "");
    }
})();
