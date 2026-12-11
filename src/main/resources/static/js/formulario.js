(function () {
  document.querySelectorAll('.telefono').forEach(function (campo) {
    campo.addEventListener('input', function () {
      var d = campo.value.replace(/\D/g, '').slice(0, 9);
      campo.value = d.length > 5 ? d.slice(0, 1) + ' ' + d.slice(1, 5) + ' ' + d.slice(5)
                  : d.length > 1 ? d.slice(0, 1) + ' ' + d.slice(1) : d;
    });
    campo.addEventListener('blur', function () {
      var d = campo.value.replace(/\D/g, '');
      if (d.length === 8) {
        d = '9' + d;
        campo.value = d.slice(0, 1) + ' ' + d.slice(1, 5) + ' ' + d.slice(5);
      }
    });
  });

  document.querySelectorAll('.rut').forEach(function (campo) {
    campo.addEventListener('input', function () {
      var limpio = campo.value.replace(/[^0-9kK]/g, '').toUpperCase().slice(0, 9);
      if (limpio.length < 2) { campo.value = limpio; return; }
      var cuerpo = limpio.slice(0, -1).replace(/K/g, '');
      campo.value = cuerpo.replace(/\B(?=(\d{3})+(?!\d))/g, '.') + '-' + limpio.slice(-1);
    });
  });

  document.querySelectorAll('.solo-letras').forEach(function (campo) {
    campo.addEventListener('input', function () {
      campo.value = campo.value.replace(/[^A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]/g, '').replace(/ {2,}/g, ' ').replace(/^ /, '');
    });
  });

  var estudiante = document.getElementById('estudianteId');
  var profesor = document.getElementById('profesorId');
  if (estudiante && profesor) {
    var filtrarProfesores = function () {
      var elegido = estudiante.options[estudiante.selectedIndex];
      var area = elegido ? elegido.getAttribute('data-area') : null;
      Array.prototype.forEach.call(profesor.options, function (op) {
        var otraArea = op.value !== '' && area !== null && op.getAttribute('data-area') !== area;
        op.hidden = otraArea;
        op.disabled = otraArea;
      });
      if (profesor.selectedOptions[0] && profesor.selectedOptions[0].disabled) { profesor.value = ''; }
    };
    estudiante.addEventListener('change', filtrarProfesores);
    filtrarProfesores();
  }

  var descripcion = document.getElementById('descripcion');
  var contador = document.getElementById('contador');
  if (descripcion && contador) {
    var actualizar = function () { contador.textContent = descripcion.value.length; };
    descripcion.addEventListener('input', actualizar);
    actualizar();
  }
})();
