(function () {
  "use strict";

  // 1. Menu lateral responsivo em telas menores
  const menuToggle = document.querySelector("[data-menu-toggle]");
  const sidebar = document.querySelector("[data-sidebar]");
  const backdrop = document.querySelector("[data-sidebar-backdrop]");

  function fecharMenu() {
    if (!sidebar || !backdrop || !menuToggle) return;
    sidebar.classList.remove("open");
    backdrop.classList.remove("open");
    menuToggle.setAttribute("aria-expanded", "false");
  }

  if (menuToggle && sidebar && backdrop) {
    menuToggle.addEventListener("click", function () {
      const aberto = sidebar.classList.toggle("open");
      backdrop.classList.toggle("open", aberto);
      menuToggle.setAttribute("aria-expanded", String(aberto));
    });

    backdrop.addEventListener("click", fecharMenu);
    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape") {
        fecharMenu();
      }
    });
  }

  // 2. Filtro instantâneo em tabelas (busca textual + filtro por atributo)
  const filterControls = document.querySelectorAll("[data-table-filter]");
  filterControls.forEach(function (control) {
    const targetSelector = control.getAttribute("data-table-filter");
    const table = document.querySelector(targetSelector);
    if (!table) return;

    const searchInput = control.querySelector("[data-search-input]");
    const statusButtons = control.querySelectorAll("[data-status-filter]");
    const emptyNotice = document.querySelector("[data-filter-empty]");
    let activeStatus = "TODOS";

    function aplicarFiltros() {
      const termo = searchInput ? searchInput.value.trim().toLowerCase() : "";
      const rows = table.querySelectorAll("tbody tr");
      let visiveis = 0;

      rows.forEach(function (row) {
        const textoLinha = (row.getAttribute("data-search-text") || row.textContent || "").toLowerCase();
        const rowStatus = row.getAttribute("data-status") || "";

        const bateTexto = termo === "" || textoLinha.includes(termo);
        const bateStatus = activeStatus === "TODOS" || rowStatus === activeStatus;

        const mostrar = bateTexto && bateStatus;
        row.hidden = !mostrar;
        if (mostrar) visiveis += 1;
      });

      if (emptyNotice) {
        emptyNotice.hidden = visiveis > 0;
      }
    }

    if (searchInput) {
      searchInput.addEventListener("input", aplicarFiltros);
    }

    statusButtons.forEach(function (btn) {
      btn.addEventListener("click", function () {
        activeStatus = btn.getAttribute("data-status-filter") || "TODOS";
        statusButtons.forEach(function (item) {
          item.classList.toggle("active", item === btn);
        });
        aplicarFiltros();
      });
    });
  });

  const dashboardValidade = document.querySelector("[data-validade-dashboard]");
  if (dashboardValidade) {
    const botoes = dashboardValidade.querySelectorAll("[data-validade-filtro]");
    const tabela = dashboardValidade.querySelector("#tabela-validade-dashboard");
    const resultado = dashboardValidade.querySelector("[data-validade-resultado]");

    botoes.forEach(function (botao) {
      botao.addEventListener("click", function () {
        const filtro = botao.getAttribute("data-validade-filtro");
        let visiveis = 0;
        if (tabela) {
          tabela.querySelectorAll("[data-validade-status]").forEach(function (linha) {
            const status = linha.getAttribute("data-validade-status");
            const mostrar = filtro === "TODOS" || filtro === status
              || (filtro === "PROXIMOS" && (status === "VENCE_HOJE" || status === "PROXIMO_DO_VENCIMENTO"));
            linha.hidden = !mostrar;
            if (mostrar) visiveis += 1;
          });
        }
        botoes.forEach(function (item) {
          item.setAttribute("aria-pressed", String(item === botao));
        });
        if (resultado) {
          resultado.textContent = visiveis === 1 ? "1 lote encontrado." : visiveis + " lotes encontrados.";
        }
      });
    });
  }

  document.querySelectorAll("[data-lote-inicial]").forEach(function (secao) {
    const opcao = secao.querySelector("[data-lote-inicial-opcao]");
    const campos = secao.querySelector("[data-lote-inicial-campos]");
    if (!opcao || !campos) return;

    function atualizarCampos() {
      campos.querySelectorAll("input").forEach(function (campo) {
        campo.disabled = !opcao.checked;
      });
    }

    opcao.addEventListener("change", atualizarCampos);
    atualizarCampos();
  });

  // 3. Abas da página de movimentações (Saída por validade vs Movimentação por lote)
  const tabTriggers = document.querySelectorAll("[data-tab-target]");
  if (tabTriggers.length > 0) {
    tabTriggers.forEach(function (btn) {
      btn.addEventListener("click", function () {
        const targetId = btn.getAttribute("data-tab-target");
        tabTriggers.forEach(function (item) {
          item.classList.toggle("active", item === btn);
          item.setAttribute("aria-selected", String(item === btn));
        });

        document.querySelectorAll("[data-tab-panel]").forEach(function (panel) {
          panel.hidden = panel.getAttribute("data-tab-panel") !== targetId;
        });
      });
    });
  }

  // 4. Diálogo de confirmação acessível para ações críticas (sem window.confirm)
  const dialog = document.getElementById("confirm-dialog");
  const dialogTitle = document.getElementById("confirm-dialog-title");
  const dialogMessage = document.getElementById("confirm-dialog-message");
  const dialogConfirmBtn = document.getElementById("confirm-dialog-submit");
  const dialogCancelBtn = document.getElementById("confirm-dialog-cancel");
  let formPendente = null;

  if (dialog && dialogConfirmBtn && dialogCancelBtn) {
    document.querySelectorAll("form[data-confirm-message]").forEach(function (form) {
      form.addEventListener("submit", function (event) {
        if (form.getAttribute("data-confirmed") === "true") {
          return;
        }
        event.preventDefault();
        formPendente = form;
        if (dialogTitle) {
          dialogTitle.textContent = form.getAttribute("data-confirm-title") || "Confirmar ação";
        }
        if (dialogMessage) {
          dialogMessage.textContent = form.getAttribute("data-confirm-message") || "Deseja prosseguir com esta operação?";
        }
        dialog.showModal();
      });
    });

    dialogConfirmBtn.addEventListener("click", function () {
      if (formPendente) {
        formPendente.setAttribute("data-confirmed", "true");
        formPendente.submit();
      }
      dialog.close();
    });

    dialogCancelBtn.addEventListener("click", function () {
      formPendente = null;
      dialog.close();
    });
  }

  // 5. Alternar visibilidade de senha nas telas de acesso
  document.querySelectorAll("[data-toggle-password]").forEach(function (button) {
    button.addEventListener("click", function () {
      const targetId = button.getAttribute("data-toggle-password");
      const input = targetId ? document.getElementById(targetId) : null;
      if (!input) return;

      const revelar = input.type === "password";
      input.type = revelar ? "text" : "password";
      button.textContent = revelar ? "Ocultar" : "Mostrar";
      button.setAttribute("aria-pressed", String(revelar));
    });
  });
})();
