function selectExpr(select) {
    document.getElementById('action').value = 'select';
    select.form.submit();
}

document.addEventListener('DOMContentLoaded', () => {
    const formulaBox = document.getElementById('calcInput');

    const storageKey = 'formulaBoxHeight';
    const savedHeight = sessionStorage.getItem(storageKey);
    if (savedHeight) {
        formulaBox.style.height = savedHeight;
    }

    const observer = new ResizeObserver(() => {
        if (formulaBox.style.height) {
            sessionStorage.setItem(storageKey, formulaBox.style.height);
        }
    });
    observer.observe(formulaBox);
});
