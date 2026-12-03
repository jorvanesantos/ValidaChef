/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useMemo, useState } from 'react';
import { Menu, X } from 'lucide-react';
import heroKitchenImg from './assets/images/hero_validachef_kitchen_1796265983954.jpg';

type Pagina =
  | 'home'
  | 'login'
  | 'cadastro'
  | 'dashboard'
  | 'insumos'
  | 'insumo-form'
  | 'lotes'
  | 'lote-form'
  | 'movimentacoes';

type TipoEstabelecimento =
  | 'RESTAURANTE'
  | 'DARK_KITCHEN'
  | 'COZINHA_INDUSTRIAL'
  | 'CONFEITARIA_PADARIA'
  | 'BAR_CAFETERIA';

type CategoriaInsumo =
  | 'PROTEINA'
  | 'HORTIFRUTI'
  | 'LATICINIO'
  | 'SECO_GRAO'
  | 'TEMPERO_CONDIMENTO'
  | 'BEBIDA'
  | 'EMBALAGEM'
  | 'OUTROS';

type UnidadeMedida = 'KG' | 'G' | 'L' | 'ML' | 'UNIDADE' | 'CAIXA' | 'PACOTE';
type StatusValidade = 'VENCIDO' | 'VENCE_HOJE' | 'PROXIMO_DO_VENCIMENTO' | 'DENTRO_DO_PRAZO' | 'ESGOTADO';
type TipoMovimentacao = 'ENTRADA' | 'SAIDA_CONSUMO' | 'DESCARTE_VENCIMENTO' | 'AJUSTE_INVENTARIO';

interface RestauranteConta {
  id: number;
  nomeRestaurante: string;
  tipoEstabelecimento: TipoEstabelecimento;
  cidadeUf: string;
  nomeResponsavel: string;
  email: string;
  senha: string;
}

interface Insumo {
  id: number;
  restauranteId: number;
  nome: string;
  categoria: CategoriaInsumo;
  unidadeMedida: UnidadeMedida;
  estoqueMinimo: number;
  observacoes: string;
}

interface Lote {
  id: number;
  restauranteId: number;
  insumoId: number;
  codigoLote: string;
  fornecedor: string;
  localArmazenamento: string;
  quantidadeInicial: number;
  quantidadeAtual: number;
  dataEntrada: string;
  dataValidade: string;
  observacoes: string;
}

interface Movimentacao {
  id: number;
  restauranteId: number;
  loteId: number;
  tipo: TipoMovimentacao;
  quantidade: number;
  motivo: string;
  dataHora: string;
}

const TIPOS_ESTABELECIMENTO: { value: TipoEstabelecimento; label: string }[] = [
  { value: 'RESTAURANTE', label: 'Restaurante' },
  { value: 'DARK_KITCHEN', label: 'Dark Kitchen' },
  { value: 'COZINHA_INDUSTRIAL', label: 'Cozinha Industrial' },
  { value: 'CONFEITARIA_PADARIA', label: 'Confeitaria / Padaria' },
  { value: 'BAR_CAFETERIA', label: 'Bar / Cafeteria' },
];

const CATEGORIAS: { value: CategoriaInsumo; label: string }[] = [
  { value: 'PROTEINA', label: 'Proteína' },
  { value: 'HORTIFRUTI', label: 'Hortifrúti' },
  { value: 'LATICINIO', label: 'Laticínio' },
  { value: 'SECO_GRAO', label: 'Secos e Grãos' },
  { value: 'TEMPERO_CONDIMENTO', label: 'Temperos e Condimentos' },
  { value: 'BEBIDA', label: 'Bebida' },
  { value: 'EMBALAGEM', label: 'Embalagem' },
  { value: 'OUTROS', label: 'Outros' },
];

const UNIDADES: { value: UnidadeMedida; sigla: string; label: string }[] = [
  { value: 'KG', sigla: 'kg', label: 'Quilograma' },
  { value: 'G', sigla: 'g', label: 'Grama' },
  { value: 'L', sigla: 'L', label: 'Litro' },
  { value: 'ML', sigla: 'mL', label: 'Mililitro' },
  { value: 'UNIDADE', sigla: 'un', label: 'Unidade' },
  { value: 'CAIXA', sigla: 'cx', label: 'Caixa' },
  { value: 'PACOTE', sigla: 'pct', label: 'Pacote' },
];

const TIPOS_MOVIMENTACAO: { value: TipoMovimentacao; label: string }[] = [
  { value: 'ENTRADA', label: 'Entrada de lote' },
  { value: 'SAIDA_CONSUMO', label: 'Saída para produção' },
  { value: 'DESCARTE_VENCIMENTO', label: 'Descarte por vencimento' },
  { value: 'AJUSTE_INVENTARIO', label: 'Ajuste de inventário' },
];

const DIAS_ALERTA = 5;

function hojeIso(): string {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function formatarDataBr(iso: string): string {
  if (!iso) return '-';
  const [y, m, d] = iso.split('-');
  return `${d}/${m}/${y}`;
}

function formatarNumero(valor: number): string {
  return valor.toLocaleString('pt-BR', { minimumFractionDigits: 3, maximumFractionDigits: 3 });
}

function calcularDiasRestantes(dataValidade: string): number {
  const hoje = new Date(`${hojeIso()}T00:00:00`);
  const validade = new Date(`${dataValidade}T00:00:00`);
  return Math.round((validade.getTime() - hoje.getTime()) / (1000 * 60 * 60 * 24));
}

function calcularStatusValidade(lote: Lote): StatusValidade {
  if (lote.quantidadeAtual <= 0) return 'ESGOTADO';
  const dias = calcularDiasRestantes(lote.dataValidade);
  if (dias < 0) return 'VENCIDO';
  if (dias === 0) return 'VENCE_HOJE';
  if (dias <= DIAS_ALERTA) return 'PROXIMO_DO_VENCIMENTO';
  return 'DENTRO_DO_PRAZO';
}

function descricaoStatus(status: StatusValidade): string {
  switch (status) {
    case 'VENCIDO':
      return 'Vencido';
    case 'VENCE_HOJE':
      return 'Vence hoje';
    case 'PROXIMO_DO_VENCIMENTO':
      return 'Próximo do vencimento';
    case 'DENTRO_DO_PRAZO':
      return 'Dentro do prazo';
    case 'ESGOTADO':
      return 'Esgotado';
  }
}

function descricaoPrazo(dias: number): string {
  if (dias < 0) return `Há ${Math.abs(dias)} dia(s)`;
  if (dias === 0) return 'Vence hoje';
  return `Em ${dias} dia(s)`;
}

function siglaUnidade(u: UnidadeMedida): string {
  return UNIDADES.find((item) => item.value === u)?.sigla ?? u;
}

function nomeCategoria(c: CategoriaInsumo): string {
  return CATEGORIAS.find((item) => item.value === c)?.label ?? c;
}

function nomeTipoMovimentacao(t: TipoMovimentacao): string {
  return TIPOS_MOVIMENTACAO.find((item) => item.value === t)?.label ?? t;
}

function ValidaChefLogo({
  variant = 'light',
  size = 'header',
}: {
  variant?: 'light' | 'dark';
  size?: 'header' | 'showcase' | 'sidebar';
}) {
  const isDark = variant === 'dark';
  const iconClass =
    size === 'sidebar'
      ? 'w-[38px] h-[38px] shrink-0 block'
      : size === 'showcase'
      ? 'w-[46px] h-[46px] shrink-0 block'
      : 'w-[34px] h-[34px] sm:w-[46px] sm:h-[46px] shrink-0 block';
  const textClass =
    size === 'sidebar'
      ? 'text-[1.48rem] leading-none tracking-tight font-bold'
      : size === 'showcase'
      ? 'text-[1.75rem] leading-none tracking-tight font-bold'
      : 'text-[1.25rem] sm:text-[1.75rem] leading-none tracking-tight font-bold';

  return (
    <span className="inline-flex items-center gap-2.5 sm:gap-3 whitespace-nowrap shrink-0">
      <svg
        xmlns="http://www.w3.org/2000/svg"
        viewBox="0 0 36 36"
        fill="none"
        aria-hidden="true"
        className={iconClass}
      >
        <rect
          x="2"
          y="2"
          width="32"
          height="32"
          rx="8"
          fill={isDark ? '#059669' : '#047857'}
          stroke={isDark ? '#6ee7b7' : undefined}
          strokeOpacity={isDark ? 0.55 : undefined}
        />
        <path
          d="M12 21V17.2C10.3 16.7 9.2 15.1 9.4 13.3C9.6 11.5 11.2 10.2 13 10.4C13.9 8.7 15.8 7.7 18 7.7C20.2 7.7 22.1 8.7 23 10.4C24.8 10.2 26.4 11.5 26.6 13.3C26.8 15.1 25.7 16.7 24 17.2V21H12Z"
          fill={isDark ? '#ffffff' : '#ecfdf5'}
        />
        <path d="M12 24.2H24" stroke="#a7f3d0" strokeWidth="2" strokeLinecap="round" />
        <path
          d="M14.2 15.1L16.9 17.7L22 12.4"
          stroke={isDark ? '#064e3b' : '#047857'}
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
      </svg>
      <span className={textClass}>ValidaChef</span>
    </span>
  );
}

function FeedbackBanner({ feedback }: { feedback: { tipo: 'sucesso' | 'erro'; texto: string } | null }) {
  if (!feedback) return null;
  return (
    <div
      role={feedback.tipo === 'erro' ? 'alert' : 'status'}
      className={`px-4 py-3 rounded-lg border text-sm font-medium ${
        feedback.tipo === 'sucesso'
          ? 'bg-[#ecfdf5] border-[#a7f3d0] text-[#047857]'
          : 'bg-red-50 border-red-200 text-red-700'
      }`}
    >
      {feedback.texto}
    </div>
  );
}

function PasswordInput({
  value,
  onChange,
  placeholder,
}: {
  value: string;
  onChange: (val: string) => void;
  placeholder: string;
}) {
  const [visivel, setVisivel] = useState(false);
  return (
    <div className="relative flex items-center">
      <input
        type={visivel ? 'text' : 'password'}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        className="w-full h-10 pl-3 pr-20 border border-[#c2d1c8] rounded-md text-sm bg-white"
      />
      <button
        type="button"
        onClick={() => setVisivel((v) => !v)}
        aria-pressed={visivel}
        className="absolute right-2 px-2 py-1 text-xs font-semibold text-[#047857] hover:bg-[#ecfdf5] rounded"
      >
        {visivel ? 'Ocultar' : 'Mostrar'}
      </button>
    </div>
  );
}

function AuthShowcase({
  titulo,
  descricao,
  itens,
  rodape,
  onVoltarInicio,
}: {
  titulo: string;
  descricao: string;
  itens: string[];
  rodape: string;
  onVoltarInicio: () => void;
}) {
  return (
    <aside className="lg:col-span-5 bg-gradient-to-br from-[#064e3b] to-[#04382b] text-white p-8 lg:p-12 flex flex-col justify-between gap-8">
      <div className="flex items-center justify-between gap-4">
        <button
          type="button"
          onClick={onVoltarInicio}
          className="text-left text-white whitespace-nowrap inline-flex items-center"
        >
          <ValidaChefLogo variant="dark" size="showcase" />
        </button>
        <button
          type="button"
          onClick={onVoltarInicio}
          className="text-xs font-semibold text-[#d1fae5] hover:text-white hover:underline whitespace-nowrap"
        >
          Voltar ao início
        </button>
      </div>
      <div className="max-w-md flex flex-col gap-4">
        <h1 className="text-3xl font-bold text-white leading-tight">{titulo}</h1>
        <p className="text-sm text-[#d1fae5] leading-relaxed">{descricao}</p>
        <ul className="mt-2 pt-4 border-t border-white/15 flex flex-col gap-2 text-sm text-[#ecfdf5]">
          {itens.map((item) => (
            <li key={item}>{item}</li>
          ))}
        </ul>
      </div>
      <div className="text-xs text-[#a7f3d0]">{rodape}</div>
    </aside>
  );
}

export default function App() {
  const [pagina, setPagina] = useState<Pagina>('home');
  const [menuAberto, setMenuAberto] = useState(false);
  const [heroImagemErro, setHeroImagemErro] = useState(false);

  const [contas, setContas] = useState<RestauranteConta[]>([]);
  const [contaAtual, setContaAtual] = useState<RestauranteConta | null>(null);

  const [insumos, setInsumos] = useState<Insumo[]>([]);
  const [lotes, setLotes] = useState<Lote[]>([]);
  const [movimentacoes, setMovimentacoes] = useState<Movimentacao[]>([]);

  const [feedback, setFeedback] = useState<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);

  // Login form
  const [loginEmail, setLoginEmail] = useState('');
  const [loginSenha, setLoginSenha] = useState('');

  // Cadastro restaurante form
  const [cadRestaurante, setCadRestaurante] = useState('');
  const [cadTipo, setCadTipo] = useState<TipoEstabelecimento | ''>('');
  const [cadCidade, setCadCidade] = useState('');
  const [cadResponsavel, setCadResponsavel] = useState('');
  const [cadEmail, setCadEmail] = useState('');
  const [cadSenha, setCadSenha] = useState('');
  const [cadConfirmarSenha, setCadConfirmarSenha] = useState('');

  // Filtros
  const [buscaInsumo, setBuscaInsumo] = useState('');
  const [filtroCategoria, setFiltroCategoria] = useState<string>('');
  const [buscaLote, setBuscaLote] = useState('');
  const [filtroStatusLote, setFiltroStatusLote] = useState<string>('TODOS');
  const [buscaMov, setBuscaMov] = useState('');
  const [filtroTipoMov, setFiltroTipoMov] = useState<string>('TODOS');

  // Formulário Insumo
  const [editandoInsumoId, setEditandoInsumoId] = useState<number | null>(null);
  const [insumoNome, setInsumoNome] = useState('');
  const [insumoCategoria, setInsumoCategoria] = useState<CategoriaInsumo | ''>('');
  const [insumoUnidade, setInsumoUnidade] = useState<UnidadeMedida | ''>('');
  const [insumoMinimo, setInsumoMinimo] = useState('0');
  const [insumoObs, setInsumoObs] = useState('');

  // Formulário Lote
  const [loteInsumoId, setLoteInsumoId] = useState<string>('');
  const [loteCodigo, setLoteCodigo] = useState('');
  const [loteQtd, setLoteQtd] = useState('');
  const [loteEntrada, setLoteEntrada] = useState(hojeIso());
  const [loteValidade, setLoteValidade] = useState('');
  const [loteFornecedor, setLoteFornecedor] = useState('');
  const [loteLocal, setLoteLocal] = useState('');
  const [loteObs, setLoteObs] = useState('');

  // Formulário Movimentação
  const [abaMov, setAbaMov] = useState<'fefo' | 'manual'>('fefo');
  const [fefoInsumoId, setFefoInsumoId] = useState('');
  const [fefoQtd, setFefoQtd] = useState('');
  const [fefoMotivo, setFefoMotivo] = useState('');
  const [manualLoteId, setManualLoteId] = useState('');
  const [manualTipo, setManualTipo] = useState<TipoMovimentacao | ''>('');
  const [manualQtd, setManualQtd] = useState('');
  const [manualMotivo, setManualMotivo] = useState('');

  const [confirmacao, setConfirmacao] = useState<{
    titulo: string;
    mensagem: string;
    aoConfirmar: () => void;
  } | null>(null);

  function navegar(destino: Pagina, limparMensagem = true) {
    if (limparMensagem) setFeedback(null);
    setPagina(destino);
    setMenuAberto(false);
  }

  function realizarCadastro(e: React.FormEvent) {
    e.preventDefault();
    const nomeRest = cadRestaurante.trim();
    const nomeResp = cadResponsavel.trim();
    const email = cadEmail.trim().toLowerCase();

    if (!nomeRest || !cadTipo || !nomeResp || !email || !cadSenha || !cadConfirmarSenha) {
      setFeedback({ tipo: 'erro', texto: 'Preencha todos os campos obrigatórios do cadastro.' });
      return;
    }
    if (cadSenha.length < 6) {
      setFeedback({ tipo: 'erro', texto: 'A senha deve ter no mínimo 6 caracteres.' });
      return;
    }
    if (cadSenha !== cadConfirmarSenha) {
      setFeedback({ tipo: 'erro', texto: 'A confirmação de senha não confere.' });
      return;
    }
    if (contas.some((c) => c.email === email)) {
      setFeedback({ tipo: 'erro', texto: 'Já existe uma conta cadastrada com este e-mail.' });
      return;
    }

    const novaConta: RestauranteConta = {
      id: Date.now(),
      nomeRestaurante: nomeRest,
      tipoEstabelecimento: cadTipo,
      cidadeUf: cadCidade.trim(),
      nomeResponsavel: nomeResp,
      email,
      senha: cadSenha,
    };
    setContas((prev) => [...prev, novaConta]);
    setCadRestaurante('');
    setCadTipo('');
    setCadCidade('');
    setCadResponsavel('');
    setCadEmail('');
    setCadSenha('');
    setCadConfirmarSenha('');
    setLoginEmail(email);
    setLoginSenha('');
    setPagina('login');
    setFeedback({
      tipo: 'sucesso',
      texto: 'Restaurante cadastrado com sucesso. Faça login para acessar o painel.',
    });
  }

  function realizarLogin(e: React.FormEvent) {
    e.preventDefault();
    const email = loginEmail.trim().toLowerCase();
    const conta = contas.find((c) => c.email === email && c.senha === loginSenha);
    if (!conta) {
      setFeedback({ tipo: 'erro', texto: 'E-mail ou senha inválidos.' });
      return;
    }
    setContaAtual(conta);
    setLoginSenha('');
    setPagina('dashboard');
    setFeedback({ tipo: 'sucesso', texto: `Bem-vindo ao painel de ${conta.nomeRestaurante}.` });
  }

  function sairDaConta() {
    setContaAtual(null);
    setPagina('login');
    setFeedback({ tipo: 'sucesso', texto: 'Sessão encerrada com sucesso.' });
  }

  const insumosDoRestaurante = useMemo(() => {
    if (!contaAtual) return [];
    return insumos
      .filter((i) => i.restauranteId === contaAtual.id)
      .slice()
      .sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'));
  }, [insumos, contaAtual]);

  const lotesDoRestaurante = useMemo(() => {
    if (!contaAtual) return [];
    return lotes.filter((l) => l.restauranteId === contaAtual.id);
  }, [lotes, contaAtual]);

  const movimentacoesDoRestaurante = useMemo(() => {
    if (!contaAtual) return [];
    return movimentacoes.filter((m) => m.restauranteId === contaAtual.id);
  }, [movimentacoes, contaAtual]);

  const resumoInsumos = useMemo(() => {
    return insumosDoRestaurante.map((insumo) => {
      const estoqueAtual = lotesDoRestaurante
        .filter((l) => l.insumoId === insumo.id)
        .reduce((acc, l) => acc + l.quantidadeAtual, 0);
      return {
        insumo,
        estoqueAtual,
        abaixoDoMinimo: estoqueAtual < insumo.estoqueMinimo,
      };
    });
  }, [insumosDoRestaurante, lotesDoRestaurante]);

  const lotesDisponiveisFefo = useMemo(() => {
    return lotesDoRestaurante
      .filter((l) => l.quantidadeAtual > 0)
      .slice()
      .sort((a, b) => a.dataValidade.localeCompare(b.dataValidade) || a.dataEntrada.localeCompare(b.dataEntrada))
      .map((lote) => {
        const insumo = insumosDoRestaurante.find((i) => i.id === lote.insumoId)!;
        const dias = calcularDiasRestantes(lote.dataValidade);
        const status = calcularStatusValidade(lote);
        return { lote, insumo, dias, status };
      })
      .filter((item) => Boolean(item.insumo));
  }, [lotesDoRestaurante, insumosDoRestaurante]);

  const lotesEmAlerta = useMemo(() => {
    return lotesDisponiveisFefo.filter((item) => item.dias <= DIAS_ALERTA);
  }, [lotesDisponiveisFefo]);

  const insumosAbaixoMinimo = useMemo(() => {
    return resumoInsumos.filter((r) => r.abaixoDoMinimo);
  }, [resumoInsumos]);

  const lotesVencidosCount = lotesEmAlerta.filter((i) => i.status === 'VENCIDO').length;
  const lotesProximosCount = lotesEmAlerta.filter(
    (i) => i.status === 'VENCE_HOJE' || i.status === 'PROXIMO_DO_VENCIMENTO'
  ).length;

  function abrirNovoInsumo() {
    setEditandoInsumoId(null);
    setInsumoNome('');
    setInsumoCategoria('');
    setInsumoUnidade('');
    setInsumoMinimo('0');
    setInsumoObs('');
    navegar('insumo-form');
  }

  function abrirEditarInsumo(insumo: Insumo) {
    setEditandoInsumoId(insumo.id);
    setInsumoNome(insumo.nome);
    setInsumoCategoria(insumo.categoria);
    setInsumoUnidade(insumo.unidadeMedida);
    setInsumoMinimo(String(insumo.estoqueMinimo));
    setInsumoObs(insumo.observacoes);
    navegar('insumo-form');
  }

  function abrirNovoLote() {
    setLoteInsumoId('');
    setLoteCodigo('');
    setLoteQtd('');
    setLoteEntrada(hojeIso());
    setLoteValidade('');
    setLoteFornecedor('');
    setLoteLocal('');
    setLoteObs('');
    navegar('lote-form');
  }

  function salvarInsumo(e: React.FormEvent) {
    e.preventDefault();
    if (!contaAtual) return;
    const nome = insumoNome.trim();
    const minimo = Number(insumoMinimo);
    if (!nome || !insumoCategoria || !insumoUnidade || Number.isNaN(minimo) || minimo < 0) {
      setFeedback({ tipo: 'erro', texto: 'Preencha todos os campos obrigatórios do insumo corretamente.' });
      return;
    }
    const duplicado = insumosDoRestaurante.some(
      (i) => i.nome.toLowerCase() === nome.toLowerCase() && i.id !== editandoInsumoId
    );
    if (duplicado) {
      setFeedback({ tipo: 'erro', texto: 'Já existe um insumo cadastrado com esse nome.' });
      return;
    }

    if (editandoInsumoId !== null) {
      setInsumos((prev) =>
        prev.map((i) =>
          i.id === editandoInsumoId
            ? {
                ...i,
                nome,
                categoria: insumoCategoria,
                unidadeMedida: insumoUnidade,
                estoqueMinimo: minimo,
                observacoes: insumoObs.trim(),
              }
            : i
        )
      );
      setPagina('insumos');
      setFeedback({ tipo: 'sucesso', texto: 'Insumo atualizado com sucesso.' });
    } else {
      const novo: Insumo = {
        id: Date.now(),
        restauranteId: contaAtual.id,
        nome,
        categoria: insumoCategoria,
        unidadeMedida: insumoUnidade,
        estoqueMinimo: minimo,
        observacoes: insumoObs.trim(),
      };
      setInsumos((prev) => [...prev, novo]);
      setPagina('insumos');
      setFeedback({ tipo: 'sucesso', texto: 'Insumo cadastrado com sucesso.' });
    }
  }

  function inativarInsumo(insumo: Insumo) {
    const saldo = lotesDoRestaurante
      .filter((l) => l.insumoId === insumo.id)
      .reduce((acc, l) => acc + l.quantidadeAtual, 0);
    if (saldo > 0) {
      setFeedback({
        tipo: 'erro',
        texto: 'Não é possível inativar um insumo que ainda possui saldo em lotes ativos.',
      });
      return;
    }
    setInsumos((prev) => prev.filter((i) => i.id !== insumo.id));
    setFeedback({ tipo: 'sucesso', texto: 'Insumo inativado com sucesso.' });
  }

  function salvarLote(e: React.FormEvent) {
    e.preventDefault();
    if (!contaAtual) return;
    const insumoId = Number(loteInsumoId);
    const codigo = loteCodigo.trim();
    const qtd = Number(loteQtd);

    if (!insumoId || !codigo || Number.isNaN(qtd) || qtd <= 0 || !loteEntrada || !loteValidade) {
      setFeedback({ tipo: 'erro', texto: 'Preencha todos os campos obrigatórios do lote corretamente.' });
      return;
    }
    if (loteValidade < loteEntrada) {
      setFeedback({ tipo: 'erro', texto: 'A data de validade não pode ser anterior à data de entrada.' });
      return;
    }
    const duplicado = lotesDoRestaurante.some(
      (l) => l.insumoId === insumoId && l.codigoLote.toLowerCase() === codigo.toLowerCase()
    );
    if (duplicado) {
      setFeedback({ tipo: 'erro', texto: 'Já existe um lote com esse código para o insumo selecionado.' });
      return;
    }

    const novoLoteId = Date.now();
    const novoLote: Lote = {
      id: novoLoteId,
      restauranteId: contaAtual.id,
      insumoId,
      codigoLote: codigo,
      fornecedor: loteFornecedor.trim(),
      localArmazenamento: loteLocal.trim(),
      quantidadeInicial: qtd,
      quantidadeAtual: qtd,
      dataEntrada: loteEntrada,
      dataValidade: loteValidade,
      observacoes: loteObs.trim(),
    };
    const agora = new Date().toLocaleString('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });

    setLotes((prev) => [...prev, novoLote]);
    setMovimentacoes((prev) => [
      {
        id: novoLoteId + 1,
        restauranteId: contaAtual.id,
        loteId: novoLoteId,
        tipo: 'ENTRADA',
        quantidade: qtd,
        motivo: `Entrada inicial do lote ${codigo}`,
        dataHora: agora,
      },
      ...prev,
    ]);
    setPagina('lotes');
    setFeedback({ tipo: 'sucesso', texto: 'Lote registrado e entrada lançada no estoque.' });
  }

  function descartarLote(lote: Lote) {
    if (!contaAtual || lote.quantidadeAtual <= 0) return;
    const agora = new Date().toLocaleString('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
    const descartado = lote.quantidadeAtual;
    setLotes((prev) => prev.map((l) => (l.id === lote.id ? { ...l, quantidadeAtual: 0 } : l)));
    setMovimentacoes((prev) => [
      {
        id: Date.now(),
        restauranteId: contaAtual.id,
        loteId: lote.id,
        tipo: 'DESCARTE_VENCIMENTO',
        quantidade: descartado,
        motivo: 'Descarte integral por vencimento',
        dataHora: agora,
      },
      ...prev,
    ]);
    setFeedback({ tipo: 'sucesso', texto: 'Descarte do lote registrado com sucesso.' });
  }

  function executarConsumoFefo(e: React.FormEvent) {
    e.preventDefault();
    if (!contaAtual) return;
    const insumoId = Number(fefoInsumoId);
    const qtd = Number(fefoQtd);
    if (!insumoId || Number.isNaN(qtd) || qtd <= 0) {
      setFeedback({ tipo: 'erro', texto: 'Selecione o insumo e informe uma quantidade maior que zero.' });
      return;
    }

    const hoje = hojeIso();
    const lotesValidos = lotesDoRestaurante
      .filter((l) => l.insumoId === insumoId && l.quantidadeAtual > 0 && l.dataValidade >= hoje)
      .slice()
      .sort((a, b) => a.dataValidade.localeCompare(b.dataValidade) || a.dataEntrada.localeCompare(b.dataEntrada));

    const disponivel = lotesValidos.reduce((acc, l) => acc + l.quantidadeAtual, 0);
    if (disponivel < qtd) {
      setFeedback({ tipo: 'erro', texto: 'Saldo válido insuficiente para atender ao consumo solicitado.' });
      return;
    }

    let restante = qtd;
    const baixas: Record<number, number> = {};
    const novasMovs: Movimentacao[] = [];
    const agora = new Date().toLocaleString('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });

    for (const lote of lotesValidos) {
      if (restante <= 0) break;
      const baixar = Math.min(lote.quantidadeAtual, restante);
      baixas[lote.id] = baixar;
      restante = Number((restante - baixar).toFixed(3));
      novasMovs.push({
        id: Date.now() + lote.id,
        restauranteId: contaAtual.id,
        loteId: lote.id,
        tipo: 'SAIDA_CONSUMO',
        quantidade: baixar,
        motivo: fefoMotivo.trim() || 'Saída automática por validade',
        dataHora: agora,
      });
    }

    setLotes((prev) =>
      prev.map((l) =>
        baixas[l.id] ? { ...l, quantidadeAtual: Number((l.quantidadeAtual - baixas[l.id]).toFixed(3)) } : l
      )
    );
    setMovimentacoes((prev) => [...novasMovs, ...prev]);
    setFefoQtd('');
    setFefoMotivo('');
    setFeedback({ tipo: 'sucesso', texto: 'Saída por validade registrada com sucesso.' });
  }

  function executarMovimentacaoManual(e: React.FormEvent) {
    e.preventDefault();
    if (!contaAtual) return;
    const loteId = Number(manualLoteId);
    const qtd = Number(manualQtd);
    const lote = lotesDoRestaurante.find((l) => l.id === loteId);

    if (!lote || !manualTipo || Number.isNaN(qtd) || qtd <= 0) {
      setFeedback({ tipo: 'erro', texto: 'Preencha lote, tipo e quantidade válidos.' });
      return;
    }

    if (manualTipo === 'SAIDA_CONSUMO' && lote.dataValidade < hojeIso()) {
      setFeedback({
        tipo: 'erro',
        texto: 'Lote vencido não pode ser baixado para produção. Realize o descarte por vencimento.',
      });
      return;
    }

    if ((manualTipo === 'SAIDA_CONSUMO' || manualTipo === 'DESCARTE_VENCIMENTO') && lote.quantidadeAtual < qtd) {
      setFeedback({ tipo: 'erro', texto: `Saldo insuficiente no lote ${lote.codigoLote}.` });
      return;
    }

    const novoSaldo =
      manualTipo === 'ENTRADA'
        ? lote.quantidadeAtual + qtd
        : manualTipo === 'AJUSTE_INVENTARIO'
        ? qtd
        : lote.quantidadeAtual - qtd;

    const agora = new Date().toLocaleString('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });

    setLotes((prev) =>
      prev.map((l) => (l.id === lote.id ? { ...l, quantidadeAtual: Number(novoSaldo.toFixed(3)) } : l))
    );
    setMovimentacoes((prev) => [
      {
        id: Date.now(),
        restauranteId: contaAtual.id,
        loteId: lote.id,
        tipo: manualTipo,
        quantidade: qtd,
        motivo: manualMotivo.trim() || nomeTipoMovimentacao(manualTipo),
        dataHora: agora,
      },
      ...prev,
    ]);
    setManualQtd('');
    setManualMotivo('');
    setFeedback({ tipo: 'sucesso', texto: 'Movimentação registrada com sucesso.' });
  }

  // ==========================================================
  // 1. PÁGINA INICIAL (PÚBLICA)
  // ==========================================================
  if (pagina === 'home') {
    return (
      <div className="min-h-screen flex flex-col bg-[#f4f7f5] text-[#0b1f1a]">
        <header className="bg-white border-b border-[#dce5df]">
          <div className="max-w-[1200px] mx-auto px-4 lg:px-8 py-4 flex items-center justify-between gap-8">
            <button
              type="button"
              onClick={() => navegar('home')}
              className="text-[#064e3b] whitespace-nowrap shrink-0 inline-flex items-center"
            >
              <ValidaChefLogo variant="light" size="header" />
            </button>

            <nav className="hidden md:flex items-center gap-7 text-sm font-medium text-[#3b5249]">
              <a href="#recursos" className="hover:text-[#064e3b] hover:underline whitespace-nowrap shrink-0">
                Recursos
              </a>
              <a href="#como-funciona" className="hover:text-[#064e3b] hover:underline whitespace-nowrap shrink-0">
                Como funciona
              </a>
              <button
                type="button"
                onClick={() => navegar('login')}
                className="hover:text-[#064e3b] hover:underline whitespace-nowrap shrink-0"
              >
                Entrar
              </button>
            </nav>

            <div className="flex items-center gap-3 shrink-0">
              <button
                type="button"
                onClick={() => navegar('login')}
                className="md:hidden px-3 py-2 text-sm font-semibold text-[#064e3b] hover:underline whitespace-nowrap"
              >
                Entrar
              </button>
              <button
                type="button"
                onClick={() => navegar('cadastro')}
                className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] hover:bg-[#065f46] rounded-md whitespace-nowrap shrink-0 transition-colors"
              >
                Cadastrar Restaurante
              </button>
            </div>
          </div>
        </header>

        <main className="flex-1">
          <section
            className="border-b border-[#dce5df]"
            style={{
              background:
                'radial-gradient(circle at 85% 15%, rgba(16, 185, 129, 0.08), transparent 45%), linear-gradient(180deg, #ffffff 0%, #f4f7f5 100%)',
            }}
          >
            <div className="max-w-[1200px] mx-auto px-4 lg:px-8 py-14 lg:py-16 grid grid-cols-1 lg:grid-cols-12 gap-10 items-stretch">
              <div className="lg:col-span-6 flex flex-col justify-center gap-5">
                <span className="text-sm font-semibold text-[#047857]">
                  Controle de insumos e validade para cozinhas profissionais
                </span>
                <h1 className="text-4xl lg:text-[46px] font-bold tracking-tight leading-[1.12] text-[#0b1f1a]">
                  Organize lotes, prazos de validade e estoque mínimo em um só lugar.
                </h1>
                <p className="text-base text-[#3b5249] leading-relaxed max-w-[54ch]">
                  O ValidaChef ajuda restaurantes e dark kitchens a reduzir desperdícios usando primeiro os insumos
                  que vencem antes, com alertas claros de validade e histórico completo de estoque.
                </p>
                <div className="flex items-center gap-5 flex-wrap pt-1">
                  <button
                    type="button"
                    onClick={() => navegar('cadastro')}
                    className="px-5 py-2.5 text-sm font-semibold text-white bg-[#047857] hover:bg-[#065f46] rounded-md whitespace-nowrap transition-colors"
                  >
                    Cadastrar Restaurante
                  </button>
                  <button
                    type="button"
                    onClick={() => navegar('login')}
                    className="text-sm font-semibold text-[#047857] hover:text-[#065f46] hover:underline whitespace-nowrap"
                  >
                    Já tenho conta — Entrar
                  </button>
                </div>
                <div className="pt-4 mt-1 border-t border-[#dce5df] flex items-center gap-3 flex-wrap text-xs sm:text-sm text-[#5c7369]">
                  <span>Prioridade automática por validade</span>
                  <span aria-hidden="true">·</span>
                  <span>Alertas de vencimento e estoque mínimo</span>
                  <span aria-hidden="true">·</span>
                  <span>Dados isolados por cozinha</span>
                </div>
              </div>

              <div className="lg:col-span-6 rounded-lg overflow-hidden border border-[#dce5df] bg-[#04382b] min-h-[340px]">
                {!heroImagemErro ? (
                  <img
                    src={heroKitchenImg}
                    alt="Cozinha profissional organizada com potes etiquetados e insumos frescos"
                    referrerPolicy="no-referrer"
                    onError={() => setHeroImagemErro(true)}
                    className="w-full h-full object-cover block"
                  />
                ) : (
                  <div className="w-full h-full min-h-[340px] bg-gradient-to-br from-[#064e3b] to-[#04382b] p-8 flex flex-col justify-end text-white">
                    <span className="text-sm font-semibold text-[#a7f3d0]">ValidaChef</span>
                    <p className="mt-1 text-lg font-bold">Controle de validade e lotes para sua cozinha</p>
                  </div>
                )}
              </div>
            </div>
          </section>

          <section id="recursos" className="max-w-[1200px] mx-auto px-4 lg:px-8 py-14">
            <div className="max-w-xl mb-8">
              <h2 className="text-2xl lg:text-3xl font-bold tracking-tight text-[#0b1f1a]">
                Estrutura pensada para a rotina da cozinha
              </h2>
              <p className="mt-2 text-sm text-[#3b5249]">
                Cada funcionalidade responde diretamente às exigências de rastreabilidade, reposição e segurança alimentar.
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
              <article className="md:col-span-2 bg-gradient-to-br from-[#064e3b] to-[#04382b] text-white border border-[#064e3b] rounded-lg p-7 grid grid-cols-1 lg:grid-cols-12 gap-6 items-center">
                <div className="lg:col-span-6 flex flex-col gap-2.5">
                  <span className="font-mono-tabular text-sm font-semibold text-[#a7f3d0]">01.</span>
                  <h3 className="text-lg font-bold text-white">Quem vence primeiro sai primeiro</h3>
                  <p className="text-sm text-[#d1fae5] leading-relaxed">
                    Ao registrar uma saída para produção, o sistema consome automaticamente os lotes válidos
                    com vencimento mais próximo primeiro e bloqueia o uso de itens vencidos.
                  </p>
                </div>
                <ul
                  aria-label="Exemplo de priorização por validade"
                  className="lg:col-span-6 border border-white/15 rounded-md bg-[#04382b]/60 divide-y divide-white/10 text-xs"
                >
                  <li className="px-3.5 py-2.5 flex items-center justify-between gap-2">
                    <span className="font-mono-tabular font-semibold text-[#a7f3d0]">LT-2026-014</span>
                    <span className="text-[#ecfdf5]">Prioridade 1 · Vence em 2 dias</span>
                    <span className="font-mono-tabular text-white">4,500 kg</span>
                  </li>
                  <li className="px-3.5 py-2.5 flex items-center justify-between gap-2">
                    <span className="font-mono-tabular font-semibold text-[#a7f3d0]">LT-2026-019</span>
                    <span className="text-[#ecfdf5]">Prioridade 2 · Vence em 8 dias</span>
                    <span className="font-mono-tabular text-white">10,000 kg</span>
                  </li>
                  <li className="px-3.5 py-2.5 flex items-center justify-between gap-2">
                    <span className="font-mono-tabular font-semibold text-[#a7f3d0]">LT-2026-022</span>
                    <span className="text-[#ecfdf5]">Prioridade 3 · Vence em 16 dias</span>
                    <span className="font-mono-tabular text-white">12,000 kg</span>
                  </li>
                </ul>
              </article>

              <article className="bg-white border border-[#dce5df] rounded-lg p-7 flex flex-col gap-2.5">
                <span className="font-mono-tabular text-sm font-semibold text-[#047857]">02.</span>
                <h3 className="text-lg font-bold text-[#0b1f1a]">Alertas objetivos de validade</h3>
                <p className="text-sm text-[#3b5249] leading-relaxed">
                  Identifique rapidamente lotes vencidos, que vencem hoje ou dentro da janela de atenção
                  antes que virem perda no estoque.
                </p>
              </article>

              <article className="bg-white border border-[#dce5df] rounded-lg p-7 flex flex-col gap-2.5">
                <span className="font-mono-tabular text-sm font-semibold text-[#047857]">03.</span>
                <h3 className="text-lg font-bold text-[#0b1f1a]">Níveis mínimos e reposição</h3>
                <p className="text-sm text-[#3b5249] leading-relaxed">
                  Compare o saldo somado dos lotes ativos com o estoque mínimo definido para cada insumo e
                  antecipe pedidos de compra.
                </p>
              </article>

              <article className="md:col-span-2 bg-white border border-[#dce5df] rounded-lg p-7 flex flex-col gap-2.5">
                <span className="font-mono-tabular text-sm font-semibold text-[#047857]">04.</span>
                <h3 className="text-lg font-bold text-[#0b1f1a]">Ambiente isolado por restaurante</h3>
                <p className="text-sm text-[#3b5249] leading-relaxed max-w-2xl">
                  Cada restaurante ou dark kitchen gerencia seu próprio catálogo de insumos, lotes, locais de
                  armazenamento e trilha completa de auditoria de movimentações.
                </p>
              </article>
            </div>
          </section>

          <section id="como-funciona" className="bg-white border-y border-[#dce5df]">
            <div className="max-w-[1200px] mx-auto px-4 lg:px-8 py-12 grid grid-cols-1 md:grid-cols-3 gap-8">
              <div className="flex flex-col gap-2">
                <span className="font-mono-tabular text-xs font-semibold text-[#047857]">Etapa 01</span>
                <h3 className="text-base font-bold text-[#0b1f1a]">Cadastre seu restaurante</h3>
                <p className="text-sm text-[#3b5249]">
                  Crie o acesso da cozinha definindo o nome do estabelecimento, tipo de operação e responsável.
                </p>
              </div>
              <div className="flex flex-col gap-2">
                <span className="font-mono-tabular text-xs font-semibold text-[#047857]">Etapa 02</span>
                <h3 className="text-base font-bold text-[#0b1f1a]">Registre insumos e lotes</h3>
                <p className="text-sm text-[#3b5249]">
                  Defina unidades de medida, estoque mínimo, fornecedor, local e data de validade de cada lote recebido.
                </p>
              </div>
              <div className="flex flex-col gap-2">
                <span className="font-mono-tabular text-xs font-semibold text-[#047857]">Etapa 03</span>
                <h3 className="text-base font-bold text-[#0b1f1a]">Monitore e dê baixa</h3>
                <p className="text-sm text-[#3b5249]">
                  Acompanhe alertas diários no painel, dê baixa rápida para produção e documente descartes.
                </p>
              </div>
            </div>
          </section>

          <section className="max-w-[1200px] mx-auto px-4 lg:px-8 py-14">
            <div className="bg-gradient-to-br from-[#064e3b] to-[#04382b] text-white rounded-lg p-8 lg:p-10 flex items-center justify-between gap-6 flex-wrap">
              <div>
                <h2 className="text-2xl font-bold text-white">
                  Comece a controlar os lotes da sua cozinha hoje
                </h2>
                <p className="mt-1.5 text-sm text-[#d1fae5] max-w-xl">
                  Acesse com sua conta existente ou crie o cadastro do seu restaurante.
                </p>
              </div>
              <div className="flex items-center gap-3 flex-wrap">
                <button
                  type="button"
                  onClick={() => navegar('cadastro')}
                  className="px-4 py-2.5 text-sm font-semibold text-[#04382b] bg-white hover:bg-[#ecfdf5] rounded-md whitespace-nowrap"
                >
                  Cadastrar Restaurante
                </button>
                <button
                  type="button"
                  onClick={() => navegar('login')}
                  className="px-4 py-2.5 text-sm font-semibold text-white border border-white/35 hover:bg-white/10 rounded-md whitespace-nowrap"
                >
                  Fazer Login
                </button>
              </div>
            </div>
          </section>
        </main>

        <footer className="bg-white border-t border-[#dce5df]">
          <div className="max-w-[1200px] mx-auto px-4 lg:px-8 py-6 flex items-center justify-between gap-4 flex-wrap text-sm text-[#5c7369]">
            <span>ValidaChef · Gestão de insumos e controle de validade</span>
            <div className="flex items-center gap-4">
              <button type="button" onClick={() => navegar('login')} className="font-semibold text-[#047857] hover:underline">
                Entrar
              </button>
              <button type="button" onClick={() => navegar('cadastro')} className="font-semibold text-[#047857] hover:underline">
                Cadastrar Restaurante
              </button>
            </div>
          </div>
        </footer>
      </div>
    );
  }

  // ==========================================================
  // 2. PÁGINA DE LOGIN
  // ==========================================================
  if (pagina === 'login') {
    return (
      <div className="min-h-screen grid grid-cols-1 lg:grid-cols-12">
        <AuthShowcase
          titulo="Controle de validade simples e seguro para a rotina da sua cozinha."
          descricao="Acesse o painel do seu restaurante para acompanhar lotes próximos do vencimento, níveis mínimos de insumos e movimentações de estoque em tempo real."
          itens={[
            'Painel de validade priorizado pelo menor prazo',
            'Prioridade automática pelo menor prazo, bloqueando itens vencidos',
            'Ambiente exclusivo e isolado por estabelecimento',
          ]}
          rodape="ValidaChef · Restaurantes e Dark Kitchens"
          onVoltarInicio={() => navegar('home')}
        />

        <main className="lg:col-span-7 bg-[#f4f7f5] p-6 lg:p-12 flex items-center justify-center">
          <section className="w-full max-w-[480px] bg-white border border-[#dce5df] rounded-lg p-8 flex flex-col gap-5">
            <div>
              <h2 className="text-2xl font-bold text-[#0b1f1a]">Entrar no ValidaChef</h2>
              <p className="mt-1 text-sm text-[#3b5249]">
                Informe o e-mail e a senha cadastrados para o seu restaurante.
              </p>
            </div>

            <FeedbackBanner feedback={feedback} />

            {contas.length === 0 && !feedback && (
              <div className="px-4 py-3 rounded-md border border-[#dce5df] bg-[#f4f7f5] text-xs text-[#3b5249]">
                Primeiro acesso nesta prévia? Clique em{' '}
                <button
                  type="button"
                  onClick={() => navegar('cadastro')}
                  className="font-semibold text-[#047857] hover:underline"
                >
                  Cadastrar restaurante
                </button>{' '}
                para criar seu estabelecimento e acessar o painel.
              </div>
            )}

            <form onSubmit={realizarLogin} className="flex flex-col gap-4">
              <div className="flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">E-mail</label>
                <input
                  type="email"
                  value={loginEmail}
                  onChange={(e) => setLoginEmail(e.target.value)}
                  placeholder="chef@seurestaurante.com"
                  className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                />
              </div>
              <div className="flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Senha</label>
                <PasswordInput
                  value={loginSenha}
                  onChange={setLoginSenha}
                  placeholder="Sua senha"
                />
              </div>
              <button
                type="submit"
                className="mt-2 h-10 px-4 text-sm font-semibold text-white bg-[#047857] hover:bg-[#065f46] rounded-md transition-colors"
              >
                Entrar no painel
              </button>
            </form>

            <div className="pt-4 border-t border-[#dce5df] flex items-center justify-between gap-3 flex-wrap text-sm text-[#3b5249]">
              <button
                type="button"
                onClick={() => navegar('home')}
                className="font-semibold text-[#047857] hover:underline"
              >
                Página inicial
              </button>
              <span>
                Não tem conta?{' '}
                <button
                  type="button"
                  onClick={() => navegar('cadastro')}
                  className="font-semibold text-[#047857] hover:underline"
                >
                  Cadastrar restaurante
                </button>
              </span>
            </div>
          </section>
        </main>
      </div>
    );
  }

  // ==========================================================
  // 3. PÁGINA DE CADASTRO DE RESTAURANTE
  // ==========================================================
  if (pagina === 'cadastro') {
    return (
      <div className="min-h-screen grid grid-cols-1 lg:grid-cols-12">
        <AuthShowcase
          titulo="Cadastre seu restaurante e organize o estoque por validade."
          descricao="Cada estabelecimento conta com seu próprio painel isolado para gerenciar insumos, fornecedores, locais de armazenamento e validade dos lotes."
          itens={[
            'Cadastro de insumos com categoria e estoque mínimo',
            'Registro de lotes com fornecedor e local de guarda',
            'Histórico completo de entradas, consumos e descartes',
          ]}
          rodape="ValidaChef · Segurança alimentar e controle operacional"
          onVoltarInicio={() => navegar('home')}
        />

        <main className="lg:col-span-7 bg-[#f4f7f5] p-6 lg:p-12 flex items-center justify-center">
          <section className="w-full max-w-[580px] bg-white border border-[#dce5df] rounded-lg p-8 flex flex-col gap-5">
            <div>
              <h2 className="text-2xl font-bold text-[#0b1f1a]">Cadastrar restaurante</h2>
              <p className="mt-1 text-sm text-[#3b5249]">
                Preencha os dados do estabelecimento e do responsável pelo acesso.
              </p>
            </div>

            <FeedbackBanner feedback={feedback} />

            <form onSubmit={realizarCadastro} className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="md:col-span-2 text-xs font-bold text-[#047857]">
                Dados do estabelecimento
              </div>

              <div className="md:col-span-2 flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Nome do restaurante</label>
                <input
                  type="text"
                  value={cadRestaurante}
                  onChange={(e) => setCadRestaurante(e.target.value)}
                  placeholder="Ex.: Bistrô Central"
                  className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                />
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Tipo de operação</label>
                <select
                  value={cadTipo}
                  onChange={(e) => setCadTipo(e.target.value as TipoEstabelecimento)}
                  className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                >
                  <option value="">Selecione...</option>
                  {TIPOS_ESTABELECIMENTO.map((t) => (
                    <option key={t.value} value={t.value}>
                      {t.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Cidade / UF (opcional)</label>
                <input
                  type="text"
                  value={cadCidade}
                  onChange={(e) => setCadCidade(e.target.value)}
                  placeholder="Ex.: São Paulo / SP"
                  className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                />
              </div>

              <div className="md:col-span-2 pt-2 border-t border-[#dce5df] text-xs font-bold text-[#047857]">
                Acesso do responsável
              </div>

              <div className="md:col-span-2 flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Nome do responsável</label>
                <input
                  type="text"
                  value={cadResponsavel}
                  onChange={(e) => setCadResponsavel(e.target.value)}
                  placeholder="Nome completo"
                  className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                />
              </div>

              <div className="md:col-span-2 flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">E-mail de acesso</label>
                <input
                  type="email"
                  value={cadEmail}
                  onChange={(e) => setCadEmail(e.target.value)}
                  placeholder="contato@restaurante.com"
                  className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                />
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Senha</label>
                <PasswordInput
                  value={cadSenha}
                  onChange={setCadSenha}
                  placeholder="Mínimo 6 caracteres"
                />
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-sm font-semibold text-[#0b1f1a]">Confirmar senha</label>
                <PasswordInput
                  value={cadConfirmarSenha}
                  onChange={setCadConfirmarSenha}
                  placeholder="Repita a senha"
                />
              </div>

              <button
                type="submit"
                className="md:col-span-2 mt-2 h-10 px-4 text-sm font-semibold text-white bg-[#047857] hover:bg-[#065f46] rounded-md transition-colors"
              >
                Concluir cadastro
              </button>
            </form>

            <div className="pt-4 border-t border-[#dce5df] flex items-center justify-between gap-3 flex-wrap text-sm text-[#3b5249]">
              <button
                type="button"
                onClick={() => navegar('home')}
                className="font-semibold text-[#047857] hover:underline"
              >
                Página inicial
              </button>
              <span>
                Já possui conta?{' '}
                <button
                  type="button"
                  onClick={() => navegar('login')}
                  className="font-semibold text-[#047857] hover:underline"
                >
                  Fazer login
                </button>
              </span>
            </div>
          </section>
        </main>
      </div>
    );
  }

  // ==========================================================
  // 4. PAINEL OPERACIONAL AUTENTICADO
  // ==========================================================
  const breadcrumbAtual =
    pagina === 'dashboard'
      ? 'Painel de Validade'
      : pagina === 'insumos'
      ? 'Insumos'
      : pagina === 'insumo-form'
      ? editandoInsumoId
        ? 'Editar Insumo'
        : 'Novo Insumo'
      : pagina === 'lotes'
      ? 'Lotes e Validade'
      : pagina === 'lote-form'
      ? 'Registrar Lote'
      : 'Movimentações';

  const insumosFiltrados = resumoInsumos.filter((r) => {
    const matchCat = !filtroCategoria || r.insumo.categoria === filtroCategoria;
    const matchTexto =
      !buscaInsumo.trim() ||
      r.insumo.nome.toLowerCase().includes(buscaInsumo.trim().toLowerCase());
    return matchCat && matchTexto;
  });

  const lotesFiltrados = lotesDisponiveisFefo.filter((item) => {
    const matchStatus = filtroStatusLote === 'TODOS' || item.status === filtroStatusLote;
    const termo = buscaLote.trim().toLowerCase();
    const matchTexto =
      !termo ||
      `${item.lote.codigoLote} ${item.insumo.nome} ${item.lote.fornecedor} ${item.lote.localArmazenamento}`
        .toLowerCase()
        .includes(termo);
    return matchStatus && matchTexto;
  });

  const movimentacoesFiltradas = movimentacoesDoRestaurante.filter((mov) => {
    const matchTipo = filtroTipoMov === 'TODOS' || mov.tipo === filtroTipoMov;
    const lote = lotesDoRestaurante.find((l) => l.id === mov.loteId);
    const insumo = lote ? insumosDoRestaurante.find((i) => i.id === lote.insumoId) : undefined;
    const termo = buscaMov.trim().toLowerCase();
    const matchTexto =
      !termo ||
      `${insumo?.nome ?? ''} ${lote?.codigoLote ?? ''} ${mov.motivo}`.toLowerCase().includes(termo);
    return matchTipo && matchTexto;
  });

  return (
    <div className="min-h-screen flex bg-[#f4f7f5] text-[#0b1f1a]">
      {menuAberto && (
        <div
          className="fixed inset-0 bg-[#0b1f1a]/45 z-30 lg:hidden"
          onClick={() => setMenuAberto(false)}
        />
      )}

      <aside
        className={`fixed lg:sticky top-0 left-0 z-40 h-screen w-64 bg-[#064e3b] text-[#ecfdf5] flex flex-col px-4 py-6 transition-transform duration-150 ${
          menuAberto ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
        }`}
      >
        <div className="flex items-center justify-between px-3 pb-6">
          <button
            type="button"
            onClick={() => navegar('dashboard')}
            className="text-white whitespace-nowrap inline-flex items-center"
          >
            <ValidaChefLogo variant="dark" size="sidebar" />
          </button>
          <button
            type="button"
            onClick={() => setMenuAberto(false)}
            className="lg:hidden p-1.5 rounded-md text-[#d1fae5] hover:bg-white/10"
            aria-label="Fechar menu"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex flex-col gap-1" aria-label="Navegação principal">
          <button
            type="button"
            onClick={() => navegar('dashboard')}
            className={`text-left px-3 py-2.5 rounded-md text-sm font-medium whitespace-nowrap transition-colors ${
              pagina === 'dashboard'
                ? 'bg-white text-[#04382b] font-bold'
                : 'text-[#d1fae5] hover:bg-white/10 hover:text-white'
            }`}
          >
            Painel de Validade
          </button>
          <button
            type="button"
            onClick={() => navegar('insumos')}
            className={`text-left px-3 py-2.5 rounded-md text-sm font-medium whitespace-nowrap transition-colors ${
              pagina === 'insumos' || pagina === 'insumo-form'
                ? 'bg-white text-[#04382b] font-bold'
                : 'text-[#d1fae5] hover:bg-white/10 hover:text-white'
            }`}
          >
            Insumos
          </button>
          <button
            type="button"
            onClick={() => navegar('lotes')}
            className={`text-left px-3 py-2.5 rounded-md text-sm font-medium whitespace-nowrap transition-colors ${
              pagina === 'lotes' || pagina === 'lote-form'
                ? 'bg-white text-[#04382b] font-bold'
                : 'text-[#d1fae5] hover:bg-white/10 hover:text-white'
            }`}
          >
            Lotes e Validade
          </button>
          <button
            type="button"
            onClick={() => navegar('movimentacoes')}
            className={`text-left px-3 py-2.5 rounded-md text-sm font-medium whitespace-nowrap transition-colors ${
              pagina === 'movimentacoes'
                ? 'bg-white text-[#04382b] font-bold'
                : 'text-[#d1fae5] hover:bg-white/10 hover:text-white'
            }`}
          >
            Movimentações
          </button>
        </nav>

        <div className="mt-auto pt-4 px-3 border-t border-white/15 flex flex-col gap-2.5">
          {contaAtual && (
            <div>
              <div className="text-sm font-semibold text-white truncate">
                {contaAtual.nomeRestaurante}
              </div>
              <div className="text-xs text-[#a7f3d0] truncate">{contaAtual.nomeResponsavel}</div>
            </div>
          )}
          <button
            type="button"
            onClick={sairDaConta}
            className="w-full py-2 px-3 rounded-md border border-white/30 text-xs font-semibold text-white hover:bg-white/10 transition-colors"
          >
            Sair da conta
          </button>
        </div>
      </aside>

      <div className="flex-1 min-w-0 flex flex-col">
        <header className="bg-white border-b border-[#dce5df] px-4 lg:px-8 py-4 flex items-center justify-between gap-6 min-h-[68px]">
          <div className="flex items-center gap-3 min-w-0">
            <button
              type="button"
              onClick={() => setMenuAberto(true)}
              className="lg:hidden inline-flex items-center justify-center w-10 h-10 border border-[#dce5df] rounded-md text-[#0b1f1a] hover:bg-[#edf3ef]"
              aria-label="Abrir menu"
            >
              <Menu className="w-5 h-5" />
            </button>
            <div className="flex items-center gap-2 text-sm text-[#5c7369] whitespace-nowrap truncate">
              <button
                type="button"
                onClick={() => navegar('dashboard')}
                className="hover:text-[#0b1f1a]"
              >
                ValidaChef
              </button>
              <span aria-hidden="true">/</span>
              <span className="font-semibold text-[#0b1f1a]">{breadcrumbAtual}</span>
            </div>
          </div>

          <div className="flex items-center gap-3 shrink-0">
            {pagina === 'insumos' ? (
              <button
                type="button"
                onClick={abrirNovoInsumo}
                className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] hover:bg-[#065f46] rounded-md whitespace-nowrap"
              >
                Novo Insumo
              </button>
            ) : pagina !== 'insumo-form' && pagina !== 'lote-form' ? (
              <button
                type="button"
                onClick={abrirNovoLote}
                className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] hover:bg-[#065f46] rounded-md whitespace-nowrap"
              >
                Registrar Lote
              </button>
            ) : null}
          </div>
        </header>

        <main className="w-full max-w-[1200px] mx-auto px-4 lg:px-8 py-7 flex flex-col gap-7">
          <FeedbackBanner feedback={feedback} />

          {pagina === 'dashboard' && (
            <>
              <div className="flex items-end justify-between gap-4 flex-wrap">
                <div>
                  <h1 className="text-2xl font-bold tracking-tight text-[#0b1f1a]">
                    Controle operacional de validade
                  </h1>
                  <p className="mt-1 text-sm text-[#3b5249]">
                    Acompanhamento de lotes próximos do vencimento e níveis mínimos de estoque.
                  </p>
                </div>
                <div className="flex items-center gap-2.5 flex-wrap">
                  <button
                    type="button"
                    onClick={() => navegar('movimentacoes')}
                    className="px-4 py-2 text-sm font-semibold text-[#0b1f1a] bg-white border border-[#c2d1c8] rounded-md hover:bg-[#edf3ef] whitespace-nowrap"
                  >
                    Dar baixa no estoque
                  </button>
                  <button
                    type="button"
                    onClick={abrirNovoInsumo}
                    className="px-4 py-2 text-sm font-semibold text-[#0b1f1a] bg-white border border-[#c2d1c8] rounded-md hover:bg-[#edf3ef] whitespace-nowrap"
                  >
                    Novo Insumo
                  </button>
                </div>
              </div>

              <section className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 bg-white border border-[#dce5df] rounded-lg divide-y sm:divide-y-0 sm:divide-x divide-[#dce5df]">
                <div className="p-5 flex flex-col gap-1.5">
                  <span className="text-xs font-semibold text-[#5c7369]">Insumos ativos</span>
                  <span className="text-3xl font-bold font-mono-tabular text-[#064e3b]">
                    {resumoInsumos.length}
                  </span>
                  <span className="text-xs text-[#3b5249]">Itens cadastrados em operação</span>
                </div>
                <div className="p-5 flex flex-col gap-1.5">
                  <span className="text-xs font-semibold text-[#5c7369]">Abaixo do mínimo</span>
                  <span
                    className={`text-3xl font-bold font-mono-tabular ${
                      insumosAbaixoMinimo.length > 0 ? 'text-amber-700' : 'text-[#064e3b]'
                    }`}
                  >
                    {insumosAbaixoMinimo.length}
                  </span>
                  <span className="text-xs text-[#3b5249]">Necessitam reposição</span>
                </div>
                <div className="p-5 flex flex-col gap-1.5">
                  <span className="text-xs font-semibold text-[#5c7369]">Vencendo em breve</span>
                  <span
                    className={`text-3xl font-bold font-mono-tabular ${
                      lotesProximosCount > 0 ? 'text-amber-700' : 'text-[#064e3b]'
                    }`}
                  >
                    {lotesProximosCount}
                  </span>
                  <span className="text-xs text-[#3b5249]">Priorizar consumo imediato</span>
                </div>
                <div className="p-5 flex flex-col gap-1.5">
                  <span className="text-xs font-semibold text-[#5c7369]">Lotes vencidos</span>
                  <span
                    className={`text-3xl font-bold font-mono-tabular ${
                      lotesVencidosCount > 0 ? 'text-red-700' : 'text-[#064e3b]'
                    }`}
                  >
                    {lotesVencidosCount}
                  </span>
                  <span className="text-xs text-[#3b5249]">Aguardando descarte</span>
                </div>
              </section>

              <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                <div className="px-6 py-4 border-b border-[#dce5df] flex items-center justify-between gap-4 flex-wrap">
                  <div>
                    <h2 className="text-base font-semibold text-[#0b1f1a]">Lotes em alerta ou vencidos</h2>
                    <p className="text-xs text-[#5c7369] mt-0.5">
                      Ordenados da menor data de validade para a maior.
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => navegar('lotes')}
                    className="px-4 py-2 text-sm font-semibold text-[#0b1f1a] bg-white border border-[#c2d1c8] rounded-md hover:bg-[#edf3ef] whitespace-nowrap"
                  >
                    Ver todos os lotes
                  </button>
                </div>

                {lotesEmAlerta.length === 0 ? (
                  <div className="px-6 py-10 text-center flex flex-col items-center gap-2.5">
                    <h3 className="text-base font-semibold text-[#0b1f1a]">
                      Nenhum lote vencido ou próximo do vencimento
                    </h3>
                    <p className="text-sm text-[#5c7369] max-w-md">
                      Os lotes ativos estão dentro do prazo de segurança ou ainda não foram registrados no estoque.
                    </p>
                    <button
                      type="button"
                      onClick={insumosDoRestaurante.length === 0 ? abrirNovoInsumo : abrirNovoLote}
                      className="mt-1 px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                    >
                      {insumosDoRestaurante.length === 0
                        ? 'Cadastrar primeiro insumo'
                        : 'Registrar primeiro lote'}
                    </button>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="border-b border-[#dce5df] text-xs font-semibold text-[#5c7369]">
                          <th className="py-3 px-5">Lote</th>
                          <th className="py-3 px-5">Insumo</th>
                          <th className="py-3 px-5">Local</th>
                          <th className="py-3 px-5 text-right">Saldo atual</th>
                          <th className="py-3 px-5">Validade</th>
                          <th className="py-3 px-5">Situação</th>
                          <th className="py-3 px-5 text-right">Ações</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#dce5df] text-sm">
                        {lotesEmAlerta.map((item) => (
                          <tr key={item.lote.id} className="hover:bg-[#ecfdf5]">
                            <td className="py-3 px-5 font-mono-tabular">{item.lote.codigoLote}</td>
                            <td className="py-3 px-5">
                              <div className="font-medium text-[#0b1f1a]">{item.insumo.nome}</div>
                              <div className="text-xs text-[#5c7369]">
                                {nomeCategoria(item.insumo.categoria)}
                              </div>
                            </td>
                            <td className="py-3 px-5 text-[#3b5249]">
                              {item.lote.localArmazenamento || 'Não informado'}
                            </td>
                            <td className="py-3 px-5 text-right font-mono-tabular">
                              {formatarNumero(item.lote.quantidadeAtual)} {siglaUnidade(item.insumo.unidadeMedida)}
                            </td>
                            <td className="py-3 px-5 font-mono-tabular">
                              {formatarDataBr(item.lote.dataValidade)}
                            </td>
                            <td className="py-3 px-5">
                              <span
                                className={`text-xs font-semibold ${
                                  item.status === 'VENCIDO' ? 'text-red-700' : 'text-amber-700'
                                }`}
                              >
                                {descricaoStatus(item.status)}
                              </span>
                            </td>
                            <td className="py-3 px-5 text-right">
                              {item.status === 'VENCIDO' ? (
                                <button
                                  type="button"
                                  onClick={() =>
                                    setConfirmacao({
                                      titulo: 'Descartar lote vencido',
                                      mensagem:
                                        'Confirma o descarte integral do saldo restante deste lote vencido?',
                                      aoConfirmar: () => descartarLote(item.lote),
                                    })
                                  }
                                  className="px-3 py-1.5 text-xs font-semibold text-red-700 border border-[#dce5df] rounded-md hover:bg-red-50"
                                >
                                  Descartar
                                </button>
                              ) : (
                                <button
                                  type="button"
                                  onClick={() => navegar('movimentacoes')}
                                  className="text-xs font-semibold text-[#047857] hover:underline"
                                >
                                  Dar baixa
                                </button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>

              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 items-start">
                <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                  <div className="px-6 py-4 border-b border-[#dce5df] flex items-center justify-between gap-4">
                    <div>
                      <h2 className="text-base font-semibold text-[#0b1f1a]">Insumos abaixo do mínimo</h2>
                      <p className="text-xs text-[#5c7369] mt-0.5">Itens que exigem nova compra ou reposição.</p>
                    </div>
                    <button
                      type="button"
                      onClick={() => navegar('insumos')}
                      className="text-xs font-semibold text-[#047857] hover:underline whitespace-nowrap"
                    >
                      Gerenciar insumos
                    </button>
                  </div>
                  {insumosAbaixoMinimo.length === 0 ? (
                    <div className="px-6 py-9 text-center">
                      <h3 className="text-sm font-semibold text-[#0b1f1a]">Estoque mínimo atendido</h3>
                      <p className="text-xs text-[#5c7369] mt-1">
                        Nenhum insumo ativo está abaixo do nível mínimo definido.
                      </p>
                    </div>
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="w-full text-left border-collapse text-sm">
                        <thead>
                          <tr className="border-b border-[#dce5df] text-xs font-semibold text-[#5c7369]">
                            <th className="py-2.5 px-5">Insumo</th>
                            <th className="py-2.5 px-5 text-right">Atual</th>
                            <th className="py-2.5 px-5 text-right">Mínimo</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#dce5df]">
                          {insumosAbaixoMinimo.map((r) => (
                            <tr key={r.insumo.id}>
                              <td className="py-2.5 px-5">{r.insumo.nome}</td>
                              <td className="py-2.5 px-5 text-right font-mono-tabular text-red-700">
                                {formatarNumero(r.estoqueAtual)} {siglaUnidade(r.insumo.unidadeMedida)}
                              </td>
                              <td className="py-2.5 px-5 text-right font-mono-tabular">
                                {formatarNumero(r.insumo.estoqueMinimo)} {siglaUnidade(r.insumo.unidadeMedida)}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </section>

                <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                  <div className="px-6 py-4 border-b border-[#dce5df] flex items-center justify-between gap-4">
                    <div>
                      <h2 className="text-base font-semibold text-[#0b1f1a]">Movimentações recentes</h2>
                      <p className="text-xs text-[#5c7369] mt-0.5">Últimos registros de entrada, consumo e descarte.</p>
                    </div>
                    <button
                      type="button"
                      onClick={() => navegar('movimentacoes')}
                      className="text-xs font-semibold text-[#047857] hover:underline whitespace-nowrap"
                    >
                      Histórico completo
                    </button>
                  </div>
                  {movimentacoesDoRestaurante.length === 0 ? (
                    <div className="px-6 py-9 text-center">
                      <h3 className="text-sm font-semibold text-[#0b1f1a]">Sem movimentações registradas</h3>
                      <p className="text-xs text-[#5c7369] mt-1">
                        As entradas de lotes, baixas de produção e descartes aparecerão aqui.
                      </p>
                    </div>
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="w-full text-left border-collapse text-sm">
                        <thead>
                          <tr className="border-b border-[#dce5df] text-xs font-semibold text-[#5c7369]">
                            <th className="py-2.5 px-5">Data</th>
                            <th className="py-2.5 px-5">Insumo / Lote</th>
                            <th className="py-2.5 px-5">Tipo</th>
                            <th className="py-2.5 px-5 text-right">Qtd</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#dce5df]">
                          {movimentacoesDoRestaurante.slice(0, 6).map((mov) => {
                            const lote = lotesDoRestaurante.find((l) => l.id === mov.loteId);
                            const insumo = lote
                              ? insumosDoRestaurante.find((i) => i.id === lote.insumoId)
                              : undefined;
                            return (
                              <tr key={mov.id}>
                                <td className="py-2.5 px-5 font-mono-tabular text-xs">{mov.dataHora}</td>
                                <td className="py-2.5 px-5">
                                  <div>{insumo?.nome ?? '-'}</div>
                                  <div className="text-xs text-[#5c7369] font-mono-tabular">
                                    {lote?.codigoLote ?? '-'}
                                  </div>
                                </td>
                                <td className="py-2.5 px-5 text-xs">{nomeTipoMovimentacao(mov.tipo)}</td>
                                <td className="py-2.5 px-5 text-right font-mono-tabular">
                                  {formatarNumero(mov.quantidade)}{' '}
                                  {insumo ? siglaUnidade(insumo.unidadeMedida) : ''}
                                </td>
                              </tr>
                            );
                          })}
                        </tbody>
                      </table>
                    </div>
                  )}
                </section>
              </div>
            </>
          )}

          {pagina === 'insumos' && (
            <>
              <div>
                <h1 className="text-2xl font-bold tracking-tight text-[#0b1f1a]">Catálogo de insumos</h1>
                <p className="mt-1 text-sm text-[#3b5249]">
                  Matérias-primas ativas, níveis mínimos e saldo consolidado por lotes.
                </p>
              </div>

              <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                <div className="px-6 py-3.5 bg-[#f4f7f5] border-b border-[#dce5df] flex items-center justify-between gap-4 flex-wrap">
                  <div className="flex items-center gap-3 flex-wrap">
                    <input
                      type="search"
                      value={buscaInsumo}
                      onChange={(e) => setBuscaInsumo(e.target.value)}
                      placeholder="Buscar insumo por nome..."
                      className="h-10 px-3 text-sm bg-white border border-[#c2d1c8] rounded-md"
                    />
                    <select
                      value={filtroCategoria}
                      onChange={(e) => setFiltroCategoria(e.target.value)}
                      aria-label="Filtrar por categoria"
                      className="h-10 px-3 text-sm bg-white border border-[#c2d1c8] rounded-md"
                    >
                      <option value="">Todas as categorias</option>
                      {CATEGORIAS.map((cat) => (
                        <option key={cat.value} value={cat.value}>
                          {cat.label}
                        </option>
                      ))}
                    </select>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      setBuscaInsumo('');
                      setFiltroCategoria('');
                    }}
                    className="text-xs font-semibold text-[#047857] hover:underline"
                  >
                    Limpar filtros
                  </button>
                </div>

                {insumosFiltrados.length === 0 ? (
                  <div className="px-6 py-10 text-center flex flex-col items-center gap-2.5">
                    <h3 className="text-base font-semibold text-[#0b1f1a]">Nenhum insumo encontrado</h3>
                    <p className="text-sm text-[#5c7369] max-w-md">
                      Cadastre os insumos utilizados na cozinha para iniciar o controle de lotes e validade.
                    </p>
                    <button
                      type="button"
                      onClick={abrirNovoInsumo}
                      className="mt-1 px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                    >
                      Cadastrar primeiro insumo
                    </button>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="border-b border-[#dce5df] text-xs font-semibold text-[#5c7369]">
                          <th className="py-3 px-5">Nome</th>
                          <th className="py-3 px-5">Categoria</th>
                          <th className="py-3 px-5 text-right">Estoque atual</th>
                          <th className="py-3 px-5 text-right">Estoque mínimo</th>
                          <th className="py-3 px-5">Situação</th>
                          <th className="py-3 px-5 text-right">Ações</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#dce5df] text-sm">
                        {insumosFiltrados.map((r) => (
                          <tr key={r.insumo.id} className="hover:bg-[#ecfdf5]">
                            <td className="py-3 px-5">
                              <div className="font-medium text-[#0b1f1a]">{r.insumo.nome}</div>
                              {r.insumo.observacoes && (
                                <div className="text-xs text-[#5c7369]">{r.insumo.observacoes}</div>
                              )}
                            </td>
                            <td className="py-3 px-5 text-[#3b5249]">
                              {nomeCategoria(r.insumo.categoria)}
                            </td>
                            <td className="py-3 px-5 text-right font-mono-tabular">
                              {formatarNumero(r.estoqueAtual)} {siglaUnidade(r.insumo.unidadeMedida)}
                            </td>
                            <td className="py-3 px-5 text-right font-mono-tabular">
                              {formatarNumero(r.insumo.estoqueMinimo)} {siglaUnidade(r.insumo.unidadeMedida)}
                            </td>
                            <td className="py-3 px-5">
                              <span
                                className={`text-xs font-semibold ${
                                  r.abaixoDoMinimo ? 'text-red-700' : 'text-[#047857]'
                                }`}
                              >
                                {r.abaixoDoMinimo ? 'Abaixo do mínimo' : 'Adequado'}
                              </span>
                            </td>
                            <td className="py-3 px-5 text-right">
                              <div className="flex items-center justify-end gap-3">
                                <button
                                  type="button"
                                  onClick={() => abrirEditarInsumo(r.insumo)}
                                  className="text-xs font-semibold text-[#047857] hover:underline"
                                >
                                  Editar
                                </button>
                                <button
                                  type="button"
                                  onClick={() =>
                                    setConfirmacao({
                                      titulo: 'Inativar insumo',
                                      mensagem:
                                        'Deseja realmente inativar este insumo? Isso só é permitido quando não há saldo em lotes ativos.',
                                      aoConfirmar: () => inativarInsumo(r.insumo),
                                    })
                                  }
                                  className="px-3 py-1.5 text-xs font-semibold text-red-700 border border-[#dce5df] rounded-md hover:bg-red-50"
                                >
                                  Inativar
                                </button>
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>
            </>
          )}

          {pagina === 'insumo-form' && (
            <>
              <div>
                <h1 className="text-2xl font-bold tracking-tight text-[#0b1f1a]">
                  {editandoInsumoId ? 'Editar insumo' : 'Cadastrar insumo'}
                </h1>
                <p className="mt-1 text-sm text-[#3b5249]">
                  Defina a categoria, unidade padrão e estoque mínimo para monitoramento.
                </p>
              </div>

              <section className="bg-white border border-[#dce5df] rounded-lg p-7 max-w-3xl">
                <form onSubmit={salvarInsumo} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                  <div className="md:col-span-2 flex flex-col gap-1.5">
                    <label className="text-sm font-semibold text-[#0b1f1a]">Nome do insumo</label>
                    <input
                      type="text"
                      value={insumoNome}
                      onChange={(e) => setInsumoNome(e.target.value)}
                      placeholder="Ex.: Filé de Peito de Frango"
                      className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                    />
                  </div>
                  <div className="flex flex-col gap-1.5">
                    <label className="text-sm font-semibold text-[#0b1f1a]">Categoria</label>
                    <select
                      value={insumoCategoria}
                      onChange={(e) => setInsumoCategoria(e.target.value as CategoriaInsumo)}
                      className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                    >
                      <option value="">Selecione...</option>
                      {CATEGORIAS.map((cat) => (
                        <option key={cat.value} value={cat.value}>
                          {cat.label}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="flex flex-col gap-1.5">
                    <label className="text-sm font-semibold text-[#0b1f1a]">Unidade de medida</label>
                    <select
                      value={insumoUnidade}
                      onChange={(e) => setInsumoUnidade(e.target.value as UnidadeMedida)}
                      className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                    >
                      <option value="">Selecione...</option>
                      {UNIDADES.map((u) => (
                        <option key={u.value} value={u.value}>
                          {u.label} ({u.sigla})
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="flex flex-col gap-1.5">
                    <label className="text-sm font-semibold text-[#0b1f1a]">Estoque mínimo</label>
                    <input
                      type="number"
                      step="0.001"
                      min="0"
                      value={insumoMinimo}
                      onChange={(e) => setInsumoMinimo(e.target.value)}
                      className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                    />
                  </div>
                  <div className="md:col-span-2 flex flex-col gap-1.5">
                    <label className="text-sm font-semibold text-[#0b1f1a]">Observações</label>
                    <textarea
                      value={insumoObs}
                      onChange={(e) => setInsumoObs(e.target.value)}
                      placeholder="Condições de armazenamento ou especificações de compra (opcional)"
                      className="min-h-[90px] p-3 border border-[#c2d1c8] rounded-md text-sm"
                    />
                  </div>
                  <div className="md:col-span-2 pt-4 border-t border-[#dce5df] flex items-center justify-end gap-3">
                    <button
                      type="button"
                      onClick={() => navegar('insumos')}
                      className="px-4 py-2 text-sm font-semibold text-[#0b1f1a] bg-white border border-[#c2d1c8] rounded-md hover:bg-[#edf3ef]"
                    >
                      Cancelar
                    </button>
                    <button
                      type="submit"
                      className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                    >
                      {editandoInsumoId ? 'Salvar alterações' : 'Cadastrar insumo'}
                    </button>
                  </div>
                </form>
              </section>
            </>
          )}

          {pagina === 'lotes' && (
            <>
              <div>
                <h1 className="text-2xl font-bold tracking-tight text-[#0b1f1a]">Lotes em estoque</h1>
                <p className="mt-1 text-sm text-[#3b5249]">
                  Lotes ativos com saldo, ordenados da validade mais próxima para a mais distante.
                </p>
              </div>

              <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                <div className="px-6 py-3.5 bg-[#f4f7f5] border-b border-[#dce5df] flex items-center justify-between gap-4 flex-wrap">
                  <input
                    type="search"
                    value={buscaLote}
                    onChange={(e) => setBuscaLote(e.target.value)}
                    placeholder="Buscar por lote, insumo ou fornecedor..."
                    className="h-10 px-3 text-sm bg-white border border-[#c2d1c8] rounded-md w-72 max-w-full"
                  />
                  <div className="inline-flex items-center gap-1 p-1 bg-[#edf3ef] rounded-md flex-wrap">
                    {[
                      { id: 'TODOS', label: 'Todos' },
                      { id: 'VENCIDO', label: 'Vencidos' },
                      { id: 'VENCE_HOJE', label: 'Vence hoje' },
                      { id: 'PROXIMO_DO_VENCIMENTO', label: 'Próximos' },
                      { id: 'DENTRO_DO_PRAZO', label: 'No prazo' },
                    ].map((btn) => (
                      <button
                        key={btn.id}
                        type="button"
                        onClick={() => setFiltroStatusLote(btn.id)}
                        className={`px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                          filtroStatusLote === btn.id
                            ? 'bg-[#064e3b] text-white font-semibold'
                            : 'text-[#3b5249] hover:text-[#0b1f1a]'
                        }`}
                      >
                        {btn.label}
                      </button>
                    ))}
                  </div>
                </div>

                {lotesFiltrados.length === 0 ? (
                  <div className="px-6 py-10 text-center flex flex-col items-center gap-2.5">
                    <h3 className="text-base font-semibold text-[#0b1f1a]">Nenhum lote disponível em estoque</h3>
                    <p className="text-sm text-[#5c7369] max-w-md">
                      Registre a entrada de um novo lote para acompanhar a validade e controlar as saídas do estoque.
                    </p>
                    <button
                      type="button"
                      onClick={insumosDoRestaurante.length === 0 ? abrirNovoInsumo : abrirNovoLote}
                      className="mt-1 px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                    >
                      {insumosDoRestaurante.length === 0
                        ? 'Cadastrar insumo primeiro'
                        : 'Registrar primeiro lote'}
                    </button>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="border-b border-[#dce5df] text-xs font-semibold text-[#5c7369]">
                          <th className="py-3 px-5">Código do lote</th>
                          <th className="py-3 px-5">Insumo</th>
                          <th className="py-3 px-5">Fornecedor / Local</th>
                          <th className="py-3 px-5 text-right">Saldo atual</th>
                          <th className="py-3 px-5">Entrada</th>
                          <th className="py-3 px-5">Validade</th>
                          <th className="py-3 px-5">Situação</th>
                          <th className="py-3 px-5 text-right">Ações</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#dce5df] text-sm">
                        {lotesFiltrados.map((item) => (
                          <tr key={item.lote.id} className="hover:bg-[#ecfdf5]">
                            <td className="py-3 px-5 font-mono-tabular">{item.lote.codigoLote}</td>
                            <td className="py-3 px-5">
                              <div className="font-medium text-[#0b1f1a]">{item.insumo.nome}</div>
                              <div className="text-xs text-[#5c7369]">
                                {nomeCategoria(item.insumo.categoria)}
                              </div>
                            </td>
                            <td className="py-3 px-5">
                              <div>{item.lote.fornecedor || 'Fornecedor não informado'}</div>
                              <div className="text-xs text-[#5c7369]">
                                {item.lote.localArmazenamento || 'Local não informado'}
                              </div>
                            </td>
                            <td className="py-3 px-5 text-right font-mono-tabular">
                              {formatarNumero(item.lote.quantidadeAtual)} {siglaUnidade(item.insumo.unidadeMedida)}
                            </td>
                            <td className="py-3 px-5 font-mono-tabular">
                              {formatarDataBr(item.lote.dataEntrada)}
                            </td>
                            <td className="py-3 px-5">
                              <div className="font-mono-tabular">{formatarDataBr(item.lote.dataValidade)}</div>
                              <div className="text-xs text-[#5c7369] font-mono-tabular">
                                {descricaoPrazo(item.dias)}
                              </div>
                            </td>
                            <td className="py-3 px-5">
                              <span
                                className={`text-xs font-semibold ${
                                  item.status === 'VENCIDO'
                                    ? 'text-red-700'
                                    : item.status === 'DENTRO_DO_PRAZO'
                                    ? 'text-[#047857]'
                                    : 'text-amber-700'
                                }`}
                              >
                                {descricaoStatus(item.status)}
                              </span>
                            </td>
                            <td className="py-3 px-5 text-right">
                              <button
                                type="button"
                                onClick={() =>
                                  setConfirmacao({
                                    titulo: 'Descartar saldo do lote',
                                    mensagem:
                                      'Confirma o descarte integral do saldo restante deste lote por vencimento ou perda?',
                                    aoConfirmar: () => descartarLote(item.lote),
                                  })
                                }
                                className="px-3 py-1.5 text-xs font-semibold text-red-700 border border-[#dce5df] rounded-md hover:bg-red-50"
                              >
                                Descartar
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>
            </>
          )}

          {pagina === 'lote-form' && (
            <>
              <div>
                <h1 className="text-2xl font-bold tracking-tight text-[#0b1f1a]">Registrar entrada de lote</h1>
                <p className="mt-1 text-sm text-[#3b5249]">
                  Informe o lote recebido, quantidade inicial e data de validade para acompanhar o vencimento.
                </p>
              </div>

              {insumosDoRestaurante.length === 0 ? (
                <section className="bg-white border border-[#dce5df] rounded-lg px-6 py-10 text-center flex flex-col items-center gap-2.5">
                  <h3 className="text-base font-semibold text-[#0b1f1a]">
                    Cadastre um insumo antes de registrar lotes
                  </h3>
                  <p className="text-sm text-[#5c7369] max-w-md">
                    Para dar entrada em um lote, é necessário ter ao menos um insumo ativo no catálogo.
                  </p>
                  <button
                    type="button"
                    onClick={abrirNovoInsumo}
                    className="mt-1 px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                  >
                    Cadastrar insumo
                  </button>
                </section>
              ) : (
                <section className="bg-white border border-[#dce5df] rounded-lg p-7 max-w-3xl">
                  <form onSubmit={salvarLote} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <div className="md:col-span-2 flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Insumo</label>
                      <select
                        value={loteInsumoId}
                        onChange={(e) => setLoteInsumoId(e.target.value)}
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                      >
                        <option value="">Selecione o insumo...</option>
                        {insumosDoRestaurante.map((i) => (
                          <option key={i.id} value={i.id}>
                            {i.nome} ({siglaUnidade(i.unidadeMedida)})
                          </option>
                        ))}
                      </select>
                    </div>
                    <div className="flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Código do lote</label>
                      <input
                        type="text"
                        value={loteCodigo}
                        onChange={(e) => setLoteCodigo(e.target.value)}
                        placeholder="Ex.: LT-2026-041"
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                      />
                    </div>
                    <div className="flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Quantidade inicial</label>
                      <input
                        type="number"
                        step="0.001"
                        min="0.001"
                        value={loteQtd}
                        onChange={(e) => setLoteQtd(e.target.value)}
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                      />
                    </div>
                    <div className="flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Data de entrada</label>
                      <input
                        type="date"
                        value={loteEntrada}
                        onChange={(e) => setLoteEntrada(e.target.value)}
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                      />
                    </div>
                    <div className="flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Data de validade</label>
                      <input
                        type="date"
                        value={loteValidade}
                        onChange={(e) => setLoteValidade(e.target.value)}
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                      />
                    </div>
                    <div className="flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Fornecedor</label>
                      <input
                        type="text"
                        value={loteFornecedor}
                        onChange={(e) => setLoteFornecedor(e.target.value)}
                        placeholder="Opcional"
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                      />
                    </div>
                    <div className="flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Local de armazenamento</label>
                      <input
                        type="text"
                        value={loteLocal}
                        onChange={(e) => setLoteLocal(e.target.value)}
                        placeholder="Ex.: Câmara Fria 01"
                        className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                      />
                    </div>
                    <div className="md:col-span-2 flex flex-col gap-1.5">
                      <label className="text-sm font-semibold text-[#0b1f1a]">Observações</label>
                      <textarea
                        value={loteObs}
                        onChange={(e) => setLoteObs(e.target.value)}
                        placeholder="Temperatura no recebimento ou notas de conferência (opcional)"
                        className="min-h-[90px] p-3 border border-[#c2d1c8] rounded-md text-sm"
                      />
                    </div>
                    <div className="md:col-span-2 pt-4 border-t border-[#dce5df] flex items-center justify-end gap-3">
                      <button
                        type="button"
                        onClick={() => navegar('lotes')}
                        className="px-4 py-2 text-sm font-semibold text-[#0b1f1a] bg-white border border-[#c2d1c8] rounded-md hover:bg-[#edf3ef]"
                      >
                        Cancelar
                      </button>
                      <button
                        type="submit"
                        className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                      >
                        Registrar lote
                      </button>
                    </div>
                  </form>
                </section>
              )}
            </>
          )}

          {pagina === 'movimentacoes' && (
            <>
              <div>
                <h1 className="text-2xl font-bold tracking-tight text-[#0b1f1a]">Movimentações de estoque</h1>
                <p className="mt-1 text-sm text-[#3b5249]">
                  Saídas por ordem de validade, ajustes manuais por lote e trilha de auditoria.
                </p>
              </div>

              <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                <div className="px-6 py-4 border-b border-[#dce5df] flex items-center justify-between gap-4 flex-wrap">
                  <div>
                    <h2 className="text-base font-semibold text-[#0b1f1a]">Registrar movimentação</h2>
                    <p className="text-xs text-[#5c7369] mt-0.5">
                      Escolha entre saída automática pelo vencimento mais próximo ou lançamento manual em um lote.
                    </p>
                  </div>
                  <div className="inline-flex items-center gap-1 p-1 bg-[#edf3ef] rounded-md">
                    <button
                      type="button"
                      onClick={() => setAbaMov('fefo')}
                      className={`px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                        abaMov === 'fefo'
                          ? 'bg-[#064e3b] text-white font-semibold'
                          : 'text-[#3b5249] hover:text-[#0b1f1a]'
                      }`}
                    >
                      Saída por validade
                    </button>
                    <button
                      type="button"
                      onClick={() => setAbaMov('manual')}
                      className={`px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                        abaMov === 'manual'
                          ? 'bg-[#064e3b] text-white font-semibold'
                          : 'text-[#3b5249] hover:text-[#0b1f1a]'
                      }`}
                    >
                      Movimentação por lote
                    </button>
                  </div>
                </div>

                <div className="p-6">
                  {abaMov === 'fefo' ? (
                    <form onSubmit={executarConsumoFefo} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                      <p className="md:col-span-2 text-xs text-[#5c7369]">
                        O sistema dá baixa primeiro nos lotes válidos que vencem antes e ignora lotes vencidos.
                      </p>
                      <div className="flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Insumo</label>
                        <select
                          value={fefoInsumoId}
                          onChange={(e) => setFefoInsumoId(e.target.value)}
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                        >
                          <option value="">Selecione o insumo...</option>
                          {insumosDoRestaurante.map((i) => (
                            <option key={i.id} value={i.id}>
                              {i.nome} ({siglaUnidade(i.unidadeMedida)})
                            </option>
                          ))}
                        </select>
                      </div>
                      <div className="flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Quantidade consumida</label>
                        <input
                          type="number"
                          step="0.001"
                          min="0.001"
                          value={fefoQtd}
                          onChange={(e) => setFefoQtd(e.target.value)}
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                        />
                      </div>
                      <div className="md:col-span-2 flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Motivo / Produção</label>
                        <input
                          type="text"
                          value={fefoMotivo}
                          onChange={(e) => setFefoMotivo(e.target.value)}
                          placeholder="Ex.: Produção turno da noite"
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                        />
                      </div>
                      <div className="md:col-span-2 flex justify-end pt-3 border-t border-[#dce5df]">
                        <button
                          type="submit"
                          className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                        >
                          Registrar saída por validade
                        </button>
                      </div>
                    </form>
                  ) : (
                    <form onSubmit={executarMovimentacaoManual} className="grid grid-cols-1 md:grid-cols-2 gap-5">
                      <div className="flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Lote</label>
                        <select
                          value={manualLoteId}
                          onChange={(e) => setManualLoteId(e.target.value)}
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                        >
                          <option value="">Selecione o lote...</option>
                          {lotesDisponiveisFefo.map((item) => (
                            <option key={item.lote.id} value={item.lote.id}>
                              {item.lote.codigoLote} · {item.insumo.nome} (
                              {formatarNumero(item.lote.quantidadeAtual)}{' '}
                              {siglaUnidade(item.insumo.unidadeMedida)})
                            </option>
                          ))}
                        </select>
                      </div>
                      <div className="flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Tipo de movimentação</label>
                        <select
                          value={manualTipo}
                          onChange={(e) => setManualTipo(e.target.value as TipoMovimentacao)}
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm bg-white"
                        >
                          <option value="">Selecione...</option>
                          {TIPOS_MOVIMENTACAO.map((t) => (
                            <option key={t.value} value={t.value}>
                              {t.label}
                            </option>
                          ))}
                        </select>
                      </div>
                      <div className="flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Quantidade</label>
                        <input
                          type="number"
                          step="0.001"
                          min="0.001"
                          value={manualQtd}
                          onChange={(e) => setManualQtd(e.target.value)}
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm font-mono-tabular"
                        />
                      </div>
                      <div className="flex flex-col gap-1.5">
                        <label className="text-sm font-semibold text-[#0b1f1a]">Motivo</label>
                        <input
                          type="text"
                          value={manualMotivo}
                          onChange={(e) => setManualMotivo(e.target.value)}
                          placeholder="Opcional"
                          className="h-10 px-3 border border-[#c2d1c8] rounded-md text-sm"
                        />
                      </div>
                      <div className="md:col-span-2 flex justify-end pt-3 border-t border-[#dce5df]">
                        <button
                          type="submit"
                          className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
                        >
                          Registrar movimentação
                        </button>
                      </div>
                    </form>
                  )}
                </div>
              </section>

              <section className="bg-white border border-[#dce5df] rounded-lg overflow-hidden">
                <div className="px-6 py-4 border-b border-[#dce5df]">
                  <h2 className="text-base font-semibold text-[#0b1f1a]">Histórico de movimentações</h2>
                  <p className="text-xs text-[#5c7369] mt-0.5">
                    Registro cronológico de entradas, consumos, descartes e ajustes.
                  </p>
                </div>

                <div className="px-6 py-3.5 bg-[#f4f7f5] border-b border-[#dce5df] flex items-center justify-between gap-4 flex-wrap">
                  <input
                    type="search"
                    value={buscaMov}
                    onChange={(e) => setBuscaMov(e.target.value)}
                    placeholder="Filtrar histórico por insumo, lote ou motivo..."
                    className="h-10 px-3 text-sm bg-white border border-[#c2d1c8] rounded-md w-72 max-w-full"
                  />
                  <div className="inline-flex items-center gap-1 p-1 bg-[#edf3ef] rounded-md flex-wrap">
                    {[
                      { id: 'TODOS', label: 'Todos' },
                      { id: 'ENTRADA', label: 'Entradas' },
                      { id: 'SAIDA_CONSUMO', label: 'Consumo' },
                      { id: 'DESCARTE_VENCIMENTO', label: 'Descarte' },
                      { id: 'AJUSTE_INVENTARIO', label: 'Ajustes' },
                    ].map((btn) => (
                      <button
                        key={btn.id}
                        type="button"
                        onClick={() => setFiltroTipoMov(btn.id)}
                        className={`px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                          filtroTipoMov === btn.id
                            ? 'bg-[#064e3b] text-white font-semibold'
                            : 'text-[#3b5249] hover:text-[#0b1f1a]'
                        }`}
                      >
                        {btn.label}
                      </button>
                    ))}
                  </div>
                </div>

                {movimentacoesFiltradas.length === 0 ? (
                  <div className="px-6 py-10 text-center">
                    <h3 className="text-base font-semibold text-[#0b1f1a]">Nenhuma movimentação registrada</h3>
                    <p className="text-sm text-[#5c7369] mt-1">
                      Ao registrar um lote ou baixar saldo em produção, a movimentação ficará documentada aqui.
                    </p>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="border-b border-[#dce5df] text-xs font-semibold text-[#5c7369]">
                          <th className="py-3 px-5">Data / Hora</th>
                          <th className="py-3 px-5">Insumo</th>
                          <th className="py-3 px-5">Lote</th>
                          <th className="py-3 px-5">Tipo</th>
                          <th className="py-3 px-5 text-right">Quantidade</th>
                          <th className="py-3 px-5">Motivo</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#dce5df] text-sm">
                        {movimentacoesFiltradas.map((mov) => {
                          const lote = lotesDoRestaurante.find((l) => l.id === mov.loteId);
                          const insumo = lote
                            ? insumosDoRestaurante.find((i) => i.id === lote.insumoId)
                            : undefined;
                          return (
                            <tr key={mov.id} className="hover:bg-[#ecfdf5]">
                              <td className="py-3 px-5 font-mono-tabular text-xs">{mov.dataHora}</td>
                              <td className="py-3 px-5">{insumo?.nome ?? '-'}</td>
                              <td className="py-3 px-5 font-mono-tabular">{lote?.codigoLote ?? '-'}</td>
                              <td className="py-3 px-5">
                                <span
                                  className={`text-xs font-semibold ${
                                    mov.tipo === 'DESCARTE_VENCIMENTO'
                                      ? 'text-red-700'
                                      : mov.tipo === 'ENTRADA'
                                      ? 'text-[#047857]'
                                      : 'text-amber-700'
                                  }`}
                                >
                                  {nomeTipoMovimentacao(mov.tipo)}
                                </span>
                              </td>
                              <td className="py-3 px-5 text-right font-mono-tabular">
                                {formatarNumero(mov.quantidade)}{' '}
                                {insumo ? siglaUnidade(insumo.unidadeMedida) : ''}
                              </td>
                              <td className="py-3 px-5 text-[#3b5249]">{mov.motivo || '-'}</td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>
            </>
          )}
        </main>
      </div>

      {confirmacao && (
        <div
          className="fixed inset-0 z-50 bg-[#0b1f1a]/45 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="bg-white border border-[#dce5df] rounded-lg max-w-md w-full p-6 shadow-xl">
            <h3 className="text-base font-bold text-[#0b1f1a]">{confirmacao.titulo}</h3>
            <p className="mt-2 text-sm text-[#3b5249]">{confirmacao.mensagem}</p>
            <div className="mt-5 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setConfirmacao(null)}
                className="px-4 py-2 text-sm font-semibold text-[#0b1f1a] bg-white border border-[#c2d1c8] rounded-md hover:bg-[#edf3ef]"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={() => {
                  confirmacao.aoConfirmar();
                  setConfirmacao(null);
                }}
                className="px-4 py-2 text-sm font-semibold text-white bg-[#047857] rounded-md hover:bg-[#065f46]"
              >
                Confirmar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
