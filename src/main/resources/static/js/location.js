// Fills the latitude and longitude boxes from the browser's location. The pages still work if you type the numbers.
(function () {
  var button = document.getElementById('use-location');
  if (!button) { return; }
  var latitude = document.getElementById('latitude');
  var longitude = document.getElementById('longitude');
  var status = document.getElementById('location-status');

  button.addEventListener('click', function () {
    if (!navigator.geolocation) {
      status.textContent = 'This browser cannot share its location. Type the numbers instead.';
      return;
    }
    status.textContent = 'Finding your location...';
    navigator.geolocation.getCurrentPosition(function (position) {
      latitude.value = position.coords.latitude.toFixed(6);
      longitude.value = position.coords.longitude.toFixed(6);
      status.textContent = 'Location filled in. Check the numbers, then save.';
    }, function () {
      status.textContent = 'Could not get your location. Type the numbers instead.';
    }, { timeout: 10000 });
  });
})();
