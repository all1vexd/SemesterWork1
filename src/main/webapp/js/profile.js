function redirectToLogin() {
    setTimeout(function() {
        window.location.href = "/login";
    }, 3000);
    console.log("Redirect scheduled");
}
