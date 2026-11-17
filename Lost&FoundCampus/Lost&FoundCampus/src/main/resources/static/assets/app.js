"use strict";
document.querySelectorAll("form[data-confirm]").forEach(form => {
  form.addEventListener("submit", event => { if (!window.confirm(form.dataset.confirm)) event.preventDefault(); });
});
document.querySelectorAll("input[type=file]").forEach(input => {
  input.addEventListener("change", () => {
    const files = [...input.files];
    const error = files.length > 3 ? "Pilih maksimal tiga foto." : files.some(f => f.size > 2 * 1024 * 1024) ? "Setiap foto maksimal 2 MB." : "";
    input.setCustomValidity(error);
    if (error) input.reportValidity();
  });
});
