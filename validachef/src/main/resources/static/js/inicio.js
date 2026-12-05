/**
 * Interações simples da página inicial pública do ValidaChef.
 * Não implementa autenticação nem regras de negócio de estoque.
 */
(function () {
  'use strict';

  var botaoMenu = document.querySelector('[data-menu-toggle]');
  var menuPrincipal = document.querySelector('[data-nav-menu]');
  var linksRolagem = document.querySelectorAll('[data-scroll-link]');

  function fecharMenuMobile() {
    if (!botaoMenu || !menuPrincipal) {
      return;
    }
    menuPrincipal.classList.remove('aberto');
    botaoMenu.setAttribute('aria-expanded', 'false');
  }

  if (botaoMenu && menuPrincipal) {
    botaoMenu.addEventListener('click', function () {
      var aberto = menuPrincipal.classList.toggle('aberto');
      botaoMenu.setAttribute('aria-expanded', String(aberto));
    });

    document.addEventListener('keydown', function (evento) {
      if (evento.key === 'Escape') {
        fecharMenuMobile();
      }
    });
  }

  linksRolagem.forEach(function (link) {
    link.addEventListener('click', function (evento) {
      var destinoId = link.getAttribute('href');
      if (!destinoId || destinoId.charAt(0) !== '#') {
        return;
      }

      var alvo = document.querySelector(destinoId);
      if (!alvo) {
        return;
      }

      evento.preventDefault();
      fecharMenuMobile();

      var reduzMovimento = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      alvo.scrollIntoView({
        behavior: reduzMovimento ? 'auto' : 'smooth',
        block: 'start'
      });
    });
  });
})();
