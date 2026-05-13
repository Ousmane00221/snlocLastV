document.addEventListener('DOMContentLoaded', () => {
  const filterForm = document.querySelector('form.card[method="get"][action], form.card[method="get"]');
  if (filterForm) {
    filterForm.addEventListener('submit', () => {
      const btns = filterForm.querySelectorAll('button[type="submit"], button:not([type])');
      btns.forEach(b => (b.disabled = true));
      setTimeout(() => btns.forEach(b => (b.disabled = false)), 1200);
    });
  }
});
