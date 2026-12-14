$(document).ready(function () {
  function showAlert(selector, type, message) {
    $(selector)
      .removeClass("d-none alert-success alert-danger alert-warning")
      .addClass("alert-" + type)
      .text(message);
  }

  function loadProfileAndTokens() {
    $("#currentAccessToken").val(localStorage.token || "");
    $("#currentRefreshToken").val(localStorage.refreshToken || "");

    $.ajax({
      type: "GET",
      url: "/users/me",
      dataType: "json",
      beforeSend: function (xhr) {
        if (localStorage.token) {
          xhr.setRequestHeader("Authorization", "Bearer " + localStorage.token);
        }
      },
      success: function (data) {
        $("#profileName").text(data.fullName);
        $("#profileEmail").text("Email: " + data.email);
        if (data.images) {
          $("#images").attr("src", data.images);
        }
        loadTokens();
      },
      error: function () {
        alert("Bạn chưa đăng nhập hoặc Token đã hết hạn / bị thu hồi!");
        localStorage.clear();
        window.location.href = "/login";
      },
    });
  }

  function loadTokens() {
    $.ajax({
      type: "GET",
      url: "/users/tokens",
      dataType: "json",
      beforeSend: function (xhr) {
        if (localStorage.token) {
          xhr.setRequestHeader("Authorization", "Bearer " + localStorage.token);
        }
      },
      success: function (tokens) {
        var rows = "";
        if (!tokens || tokens.length === 0) {
          rows = '<tr><td colspan="5" class="text-center text-muted py-3">Chưa có token nào.</td></tr>';
        } else {
          tokens.forEach(function (t) {
            var statusBadge = (!t.revoked && !t.expired)
              ? '<span class="badge bg-success">Đang hoạt động</span>'
              : '<span class="badge bg-danger">Đã thu hồi / Hết hạn</span>';
            var exp = t.expiresAt ? t.expiresAt.replace("T", " ").substring(0, 19) : "";
            rows += "<tr>"
              + "<td>" + t.id + "</td>"
              + "<td class='font-monospace'>" + t.tokenPreview + "</td>"
              + "<td class='font-monospace'>" + t.refreshToken + "</td>"
              + "<td>" + statusBadge + "</td>"
              + "<td>" + exp + "</td>"
              + "</tr>";
          });
        }
        $("#tokenTableBody").html(rows);
      },
    });
  }

  if (window.location.pathname === "/user/profile") {
    loadProfileAndTokens();
  }

  $("#Login").click(function () {
    var basicInfo = JSON.stringify({
      email: $("#email").val(),
      password: $("#password").val(),
    });

    $.ajax({
      type: "POST",
      url: "/auth/login",
      dataType: "json",
      contentType: "application/json; charset=utf-8",
      data: basicInfo,
      success: function (data) {
        localStorage.token = data.token;
        localStorage.refreshToken = data.refreshToken;
        window.location.href = "/user/profile";
      },
      error: function () {
        showAlert("#authAlert", "danger", "Đăng nhập thất bại! Kiểm tra lại Email hoặc Mật khẩu.");
      },
    });
  });

  $("#Signup").click(function () {
    var payload = JSON.stringify({
      fullName: $("#regFullName").val(),
      email: $("#regEmail").val(),
      password: $("#regPassword").val(),
    });

    $.ajax({
      type: "POST",
      url: "/auth/signup",
      dataType: "json",
      contentType: "application/json; charset=utf-8",
      data: payload,
      success: function (user) {
        showAlert("#authAlert", "success", "Đăng ký thành công cho " + user.email + "! Hãy chuyển sang tab Đăng nhập.");
        $("#email").val(user.email);
      },
      error: function (xhr) {
        var msg = (xhr.responseJSON && xhr.responseJSON.description) || "Đăng ký thất bại!";
        showAlert("#authAlert", "danger", msg);
      },
    });
  });

  $("#RefreshTokenBtn").click(function () {
    $.ajax({
      type: "POST",
      url: "/auth/refresh-token",
      dataType: "json",
      contentType: "application/json; charset=utf-8",
      data: JSON.stringify({ refreshToken: localStorage.refreshToken }),
      success: function (data) {
        localStorage.token = data.token;
        localStorage.refreshToken = data.refreshToken;
        showAlert("#statusAlert", "success", "Đã làm mới Access Token & Refresh Token thành công! Token cũ đã tự động bị revoke trong DB.");
        loadProfileAndTokens();
      },
      error: function (xhr) {
        var msg = (xhr.responseJSON && xhr.responseJSON.description) || "Làm mới token thất bại!";
        showAlert("#statusAlert", "danger", msg);
      },
    });
  });

  $("#RevokeTokenBtn").click(function () {
    $.ajax({
      type: "POST",
      url: "/auth/revoke",
      contentType: "application/json; charset=utf-8",
      data: JSON.stringify({ refreshToken: localStorage.refreshToken }),
      beforeSend: function (xhr) {
        if (localStorage.token) {
          xhr.setRequestHeader("Authorization", "Bearer " + localStorage.token);
        }
      },
      success: function () {
        showAlert("#statusAlert", "warning", "Token đã bị thu hồi (Revoke) trong Database! Đang thử gọi lại /users/me để kiểm tra...");
        setTimeout(function () {
          loadProfileAndTokens();
        }, 900);
      },
    });
  });

  $("#ReloadTokensBtn").click(function () {
    loadTokens();
  });

  $("#Logout").click(function () {
    $.ajax({
      type: "POST",
      url: "/auth/logout",
      contentType: "application/json; charset=utf-8",
      data: JSON.stringify({ refreshToken: localStorage.refreshToken }),
      beforeSend: function (xhr) {
        if (localStorage.token) {
          xhr.setRequestHeader("Authorization", "Bearer " + localStorage.token);
        }
      },
      complete: function () {
        localStorage.clear();
        window.location.href = "/login";
      },
    });
  });
});
