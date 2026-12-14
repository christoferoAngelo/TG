import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { initializeApp } from 'firebase/app';
import { getAuth, createUserWithEmailAndPassword, signOut } from 'firebase/auth';
import { auth, firebaseConfig } from "../../config/firebaseConfig";
import { apenasDigitos, mascararTelefone } from "../../services/documentos";
import './NovoAdminTab.css';

const EMAIL_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

function mensagemEmail(valor) {
  const email = String(valor || "").trim();
  if (!email) return "Digite o e-mail.";
  if (!email.includes("@")) {
    return "Inclua um @ no e-mail. Falta o domínio, como @empresa.com.";
  }
  const [local, dominio] = email.split("@");
  if (!local || !dominio || !dominio.includes(".")) {
    return "O e-mail precisa ter um domínio depois do @. Ex.: nome@empresa.com.";
  }
  if (!EMAIL_VALIDO.test(email)) return "Digite um e-mail válido.";
  return "";
}

function validarAdmin(dados, editando) {
  const erros = {};
  const nome = dados.nome.trim();
  if (!nome) erros.nome = "Informe o nome completo.";
  else if (nome.length < 3) erros.nome = "O nome precisa ter pelo menos 3 caracteres.";

  if (!editando) {
    const email = mensagemEmail(dados.email);
    if (email) erros.email = email;
    if (dados.senha.length < 6) erros.senha = "A senha precisa ter pelo menos 6 caracteres.";
    else if (dados.senha !== dados.confirmarSenha) erros.confirmarSenha = "As senhas não coincidem.";
  }

  const digitos = apenasDigitos(dados.telefone);
  if (digitos.length > 0 && (digitos.length < 10 || digitos.length > 11)) {
    erros.telefone = "Informe o telefone com DDD, só com números. Ex.: (11) 99999-9999.";
  }
  return erros;
}

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export default function NovoAdminTab() {
  // --------------------------------------------------------------------------
  // ESTADOS
  // --------------------------------------------------------------------------
  const [admins, setAdmins] = useState([]);
  const [loadingList, setLoadingList] = useState(true);
  
  const [formData, setFormData] = useState({
    nome: '',
    email: '',
    telefone: '',
    senha: '',
    confirmarSenha: ''
  });
  
  const [loading, setLoading] = useState(false);
  const [mensagem, setMensagem] = useState(null);
  const [erro, setErro] = useState(null);
  const [errosCampos, setErrosCampos] = useState({});
  const [pendenteExcluir, setPendenteExcluir] = useState(null);
  
  // Controle do modo de Edição
  const [isEditing, setIsEditing] = useState(false);
  const [adminEmEdicao, setAdminEmEdicao] = useState(null);

  const ADMIN_MASTER = 'locafesta.suporte@gmail.com';
  const ehMaster = (admin) => (admin?.email || '').toLowerCase() === ADMIN_MASTER;

  // --------------------------------------------------------------------------
  // FUNÇÃO AUXILIAR DE AUTENTICAÇÃO (AGUARDA O FIREBASE INICIALIZAR)
  // --------------------------------------------------------------------------



  const obterConfigComToken = async () => { // Aguarda o Firebase terminar de restaurar a sessão
    const user = auth.currentUser; if (!user) { throw new Error( "Usuário não autenticado. Faça login novamente." ); } 
    // Obtém o token atual da sessão 
    const token = await user.getIdToken(); if (!token) { throw new Error( "Não foi possível obter o token de autenticação." ); 

    } console.log("Token Firebase obtido:", { uid: user.uid, email: user.email, tokenPresente: !!token }); 
    return { headers: { Authorization: `Bearer ${token}` } }; };


  // --------------------------------------------------------------------------
  // EFEITOS
  // --------------------------------------------------------------------------
  useEffect(() => {
    carregarAdmins();
  }, []);

  const carregarAdmins = async () => {
    setLoadingList(true);
    setErro(null);
    try {
      const config = await obterConfigComToken();
      
      const response = await axios.get(`${API_BASE_URL}/api/users`, config);
      
      const todosUsuarios = Array.isArray(response.data) ? response.data : (response.data.content || []);
      const apenasAdmins = todosUsuarios.filter(u => u.admin || u.isAdmin);
      setAdmins(apenasAdmins);
    } catch (err) {
      console.error("Erro ao carregar lista de administradores:", err);
      setErro("Não foi possível carregar a lista de administradores. Verifique sua sessão.");
    } finally {
      setLoadingList(false);
    }
  };

  // --------------------------------------------------------------------------
  // HANDLERS DE FORMULÁRIO (CRIAR E EDITAR)
  // --------------------------------------------------------------------------
  const FORM_VAZIO = { nome: '', email: '', telefone: '', senha: '', confirmarSenha: '' };

  const handleChange = (e) => {
    const { name, value } = e.target;
    const proximo = name === "telefone" ? mascararTelefone(value) : value;
    setFormData((atual) => ({ ...atual, [name]: proximo }));
    setErrosCampos((atual) => {
      if (!atual[name]) return atual;
      const limpo = { ...atual };
      delete limpo[name];
      return limpo;
    });
  };

  const aoSairCampo = (campo) => {
    if (!String(formData[campo] || "").trim()) return;
    const encontrados = validarAdmin(formData, isEditing);
    setErrosCampos((atual) => {
      const proximo = { ...atual };
      if (encontrados[campo]) proximo[campo] = encontrados[campo];
      else delete proximo[campo];
      return proximo;
    });
  };

  const cancelarEdicao = () => {
    setIsEditing(false);
    setAdminEmEdicao(null);
    setFormData(FORM_VAZIO);
    setErrosCampos({});
    setMensagem(null);
    setErro(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const encontrados = validarAdmin(formData, isEditing);
    if (Object.keys(encontrados).length > 0) {
      setErrosCampos(encontrados);
      setErro(null);
      const ordem = ["nome", "email", "telefone", "senha", "confirmarSenha"];
      const primeiro = ordem.find((campo) => encontrados[campo]);
      document.getElementById(`adm-${primeiro}`)?.focus();
      return;
    }

    setLoading(true);
    setMensagem(null);
    setErro(null);
    setErrosCampos({});

    try {
      const config = await obterConfigComToken();

      if (isEditing) {
        // --- FLUXO DE EDIÇÃO ---
        const id = adminEmEdicao.id || adminEmEdicao.firebaseUid;
        
        await axios.put(`${API_BASE_URL}/api/users/${id}`, {
          nome: formData.nome.trim(),
          telefone: formData.telefone,
          email: formData.email.trim()
        }, config); 

        setMensagem(`Administrador "${formData.nome.trim()}" atualizado com sucesso!`);
        setIsEditing(false);
        setAdminEmEdicao(null);
        setFormData(FORM_VAZIO);
        setErrosCampos({});

      } else {
        // --- FLUXO DE CRIAÇÃO ---
        const secondaryApp = initializeApp(firebaseConfig, `SecondaryApp-${Date.now()}`);
        const secondaryAuth = getAuth(secondaryApp);

        const userCredential = await createUserWithEmailAndPassword(
          secondaryAuth,
          formData.email.trim(),
          formData.senha
        );
        
        const user = userCredential.user;
        const uidDoFirebase = user.uid;

        await signOut(secondaryAuth);

        await axios.post(`${API_BASE_URL}/api/users/admin`, {
          firebaseUid: uidDoFirebase,
          nome: formData.nome.trim(),
          email: formData.email.trim(),
          telefone: formData.telefone
        }, config);

        setMensagem(`Administrador "${formData.nome}" cadastrado com sucesso!`);
        setFormData(FORM_VAZIO);
      }
      
      carregarAdmins();

    } catch (err) {
      console.error("Erro ao salvar administrador:", err);
      
      if (err.code === 'auth/email-already-in-use') {
        setErro("Este e-mail já está em uso no sistema.");
      } else if (err.code === 'auth/weak-password') {
         setErro("A senha deve ter pelo menos 6 caracteres.");
      } else if (err.code === 'auth/invalid-email') { 
         setErro("O formato do e-mail é inválido.");
      } else {
        setErro(err.message || `Erro ao ${isEditing ? 'atualizar' : 'cadastrar'} o administrador.`);
      }
    } finally {
      setLoading(false);
    }
  };

  // --------------------------------------------------------------------------
  // HANDLERS DA TABELA (EDITAR E EXCLUIR)
  // --------------------------------------------------------------------------
  const handleEditClick = (admin) => {
    setIsEditing(true);
    setAdminEmEdicao(admin);
    setFormData({
      nome: admin.nome || '',
      email: admin.email || '',
      telefone: mascararTelefone(admin.telefone || ''),
      senha: '',
      confirmarSenha: ''
    });
    setErrosCampos({});
    setMensagem(null);
    setErro(null);
    
    window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });
  };

  const handleDeleteClick = (admin) => {
    setMensagem(null);
    setErro(null);
    if (ehMaster(admin)) {
      setErro('O administrador master não pode ser excluído.');
      return;
    }
    if (admins.length <= 1) {
      setErro('O sistema precisa de pelo menos um administrador.');
      return;
    }
    setPendenteExcluir(admin);
  };

  const confirmarExclusao = async () => {
    if (!pendenteExcluir) return;
    try {
      const config = await obterConfigComToken();
      const id = pendenteExcluir.id || pendenteExcluir.firebaseUid;
      await axios.delete(`${API_BASE_URL}/api/users/${id}`, config);
      setMensagem('Administrador excluído com sucesso.');
      carregarAdmins();
    } catch (err) {
      console.error('Erro ao excluir administrador:', err);
      const msg = err.response?.data;
      setErro(typeof msg === 'string' && msg ? msg : 'Erro ao excluir administrador.');
    } finally {
      setPendenteExcluir(null);
    }
  };

  // --------------------------------------------------------------------------
  // RENDERIZAÇÃO
  // --------------------------------------------------------------------------
  return (
    <div className="admin-form-container">
      {/* SEÇÃO 1: LISTA DE ADMINISTRADORES */}
      <div className="content-box">
        <h3>Equipe atual</h3>
        <p className="section-description">Contas com privilégio de administração.</p>
        
        {mensagem && <div className="adm-sucesso" role="status">{mensagem}</div>}
        {erro && <div className="error-message" role="alert">{erro}</div>}

        {loadingList ? (
          <div className="adm-vazio"><p>Carregando administradores…</p></div>
        ) : (
          <div className="table-responsive">
            <table className="admin-table">
              <thead>
                <tr>
                  <th className="admin-th">Nome</th>
                  <th className="admin-th">E-mail</th>
                  <th className="admin-th">Telefone</th>
                  <th className="admin-th">Ações</th>
                </tr>
              </thead>
              <tbody>
                {admins.map((adm) => (
                  <tr key={adm.id || adm.firebaseUid}>
                    <td className="admin-td"><strong>{adm.nome || 'N/I'}</strong></td>
                    <td className="admin-td">{adm.email}</td>
                    <td className="admin-td">{adm.telefone || 'N/I'}</td>
                    <td className="admin-td action-buttons">
                      <button
                        type="button"
                        className="btn-sm btn-edit"
                        onClick={() => handleEditClick(adm)}
                      >
                        Editar
                      </button>
                      {!ehMaster(adm) && (
                        <button
                          type="button"
                          className="btn-sm btn-delete"
                          onClick={() => handleDeleteClick(adm)}
                        >
                          Excluir
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* SEÇÃO 2: FORMULÁRIO DE CRIAÇÃO / EDIÇÃO */}
      <div className="content-box">
        <h3>{isEditing ? 'Editar administrador' : 'Novo administrador'}</h3>
        <p className="section-description">
          {isEditing
            ? 'Atualize os dados de contato da conta selecionada.'
            : 'Crie um acesso para quem vai operar este painel.'}
        </p>
        
        {mensagem && <div className="adm-sucesso" role="status">{mensagem}</div>}
        {erro && <div className="error-message" role="alert">{erro}</div>}

        <form onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label className="filter-label" htmlFor="adm-nome">Nome Completo:</label>
            <input
              id="adm-nome"
              type="text"
              name="nome"
              value={formData.nome}
              onChange={handleChange}
              onBlur={() => aoSairCampo("nome")}
              placeholder="Ex: Maria Silva"
              className="adm-campo"
              autoComplete="name"
              maxLength={80}
              aria-invalid={Boolean(errosCampos.nome)}
              aria-describedby={errosCampos.nome ? "erro-adm-nome" : undefined}
            />
            {errosCampos.nome && <p id="erro-adm-nome" className="adm-campo-erro" role="alert">{errosCampos.nome}</p>}
          </div>

          <div className="form-group">
            <label className="filter-label" htmlFor="adm-email">E-mail Corporativo:</label>
            <input
              id="adm-email"
              type="text"
              name="email"
              inputMode="email"
              value={formData.email}
              onChange={handleChange}
              onBlur={() => aoSairCampo("email")}
              placeholder="nome@empresa.com"
              className="adm-campo"
              autoComplete="email"
              maxLength={254}
              disabled={isEditing}
              title={isEditing ? "Não é possível alterar o e-mail de uma conta existente." : ""}
              aria-invalid={Boolean(errosCampos.email)}
              aria-describedby={errosCampos.email ? "erro-adm-email" : undefined}
            />
            {errosCampos.email && <p id="erro-adm-email" className="adm-campo-erro" role="alert">{errosCampos.email}</p>}
          </div>

          <div className="form-group">
            <label className="filter-label" htmlFor="adm-telefone">Telefone:</label>
            <input
              id="adm-telefone"
              type="tel"
              name="telefone"
              inputMode="numeric"
              value={formData.telefone}
              onChange={handleChange}
              onBlur={() => aoSairCampo("telefone")}
              placeholder="(11) 99999-9999"
              className="adm-campo"
              autoComplete="tel"
              maxLength={15}
              aria-invalid={Boolean(errosCampos.telefone)}
              aria-describedby={errosCampos.telefone ? "erro-adm-telefone" : undefined}
            />
            {errosCampos.telefone && <p id="erro-adm-telefone" className="adm-campo-erro" role="alert">{errosCampos.telefone}</p>}
          </div>

          {!isEditing && (
            <>
              <div className="form-group">
                <label className="filter-label" htmlFor="adm-senha">Senha Temporária:</label>
                <input
                  id="adm-senha"
                  type="password"
                  name="senha"
                  value={formData.senha}
                  onChange={handleChange}
                  onBlur={() => aoSairCampo("senha")}
                  placeholder="Mínimo de 6 caracteres"
                  className="adm-campo"
                  autoComplete="new-password"
                  maxLength={64}
                  aria-invalid={Boolean(errosCampos.senha)}
                  aria-describedby={errosCampos.senha ? "erro-adm-senha" : undefined}
                />
                {errosCampos.senha && <p id="erro-adm-senha" className="adm-campo-erro" role="alert">{errosCampos.senha}</p>}
              </div>
              <div className="form-group">
                <label className="filter-label" htmlFor="adm-confirmarSenha">Confirmar senha:</label>
                <input
                  id="adm-confirmarSenha"
                  type="password"
                  name="confirmarSenha"
                  value={formData.confirmarSenha}
                  onChange={handleChange}
                  onBlur={() => aoSairCampo("confirmarSenha")}
                  placeholder="Repita a senha"
                  className="adm-campo"
                  autoComplete="new-password"
                  maxLength={64}
                  aria-invalid={Boolean(errosCampos.confirmarSenha)}
                  aria-describedby={errosCampos.confirmarSenha ? "erro-adm-confirmar" : undefined}
                />
                {errosCampos.confirmarSenha && (
                  <p id="erro-adm-confirmar" className="adm-campo-erro" role="alert">{errosCampos.confirmarSenha}</p>
                )}
              </div>
            </>
          )}

          <div className="adm-acoes">
            <button type="submit" className="btn btn-destaque" disabled={loading}>
              {loading
                ? 'Salvando…'
                : (isEditing ? 'Salvar alterações' : 'Cadastrar administrador')
              }
            </button>

            {isEditing && (
              <button
                type="button"
                className="btn btn-cancelar"
                onClick={cancelarEdicao}
              >
                Cancelar
              </button>
            )}
          </div>
        </form>
      </div>

      {pendenteExcluir && (
        <div className="adm-confirm" role="dialog" aria-modal="true">
          <div className="adm-confirm-caixa">
            <h4>Excluir administrador?</h4>
            <p>Remover “{pendenteExcluir.nome || pendenteExcluir.email}” da equipe.</p>
            <div className="adm-confirm-acoes">
              <button type="button" className="btn" onClick={() => setPendenteExcluir(null)}>Cancelar</button>
              <button type="button" className="btn btn-delete" onClick={confirmarExclusao}>Excluir</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}