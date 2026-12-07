// BloodLink extras. The site works without this file. It only adds confirmations and small checks.
(function () {
  // 1. Ask before sending any form that has a data-confirm message.
  document.addEventListener('submit', function (event) {
    var form = event.target;
    var message = form.getAttribute && form.getAttribute('data-confirm');
    if (message && !window.confirm(message)) {
      event.preventDefault();
    }
  });

  // 2. Close the phone menu after choosing a link.
  var menu = document.querySelector('.mobile-menu');
  if (menu) {
    menu.addEventListener('click', function (event) {
      if (event.target.closest('a')) { menu.removeAttribute('open'); }
    });
    document.addEventListener('keydown', function (event) {
      if (event.key === 'Escape') { menu.removeAttribute('open'); }
    });
  }

  // 3. Donor age 18 to 65: limit the birth date picker (the server checks again).
  var birth = document.querySelector('input[data-age-min]');
  if (birth) {
    var today = new Date();
    function iso(d) {
      var month = String(d.getMonth() + 1).padStart(2, '0');
      var day = String(d.getDate()).padStart(2, '0');
      return d.getFullYear() + '-' + month + '-' + day;
    }
    function dateYearsAgo(years) {
      return iso(new Date(today.getFullYear() - years, today.getMonth(), today.getDate()));
    }
    birth.max = dateYearsAgo(parseInt(birth.getAttribute('data-age-min'), 10));
    // Age 65 is allowed until the day before the 66th birthday, so the earliest date is one day after "66 years ago".
    var earliest = new Date(today.getFullYear() - (parseInt(birth.getAttribute('data-age-max'), 10) + 1), today.getMonth(), today.getDate() + 1);
    birth.min = iso(earliest);
    birth.addEventListener('input', function () {
      if (birth.value && (birth.value > birth.max || birth.value < birth.min)) {
        birth.setCustomValidity('Donors must be between 18 and 65 years old.');
      } else {
        birth.setCustomValidity('');
      }
    });
  }

  // 4. Units stepper buttons (1 to 10).
  document.querySelectorAll('.stepper-input').forEach(function (box) {
    var input = box.querySelector('input');
    box.querySelectorAll('button[data-step]').forEach(function (button) {
      button.addEventListener('click', function () {
        var value = parseInt(input.value, 10);
        if (isNaN(value)) { value = 0; }
        var next = value + parseInt(button.getAttribute('data-step'), 10);
        input.value = Math.min(10, Math.max(1, next));
      });
    });
  });

  // 5. Live character counter for the note box.
  document.querySelectorAll('[data-count-for]').forEach(function (counter) {
    var box = document.getElementById(counter.getAttribute('data-count-for'));
    if (!box) { return; }
    var max = counter.getAttribute('data-max');
    function update() { counter.textContent = box.value.length + ' / ' + max + ' characters'; }
    box.addEventListener('input', update);
    update();
  });
})();
