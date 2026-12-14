import React, { useEffect, useState } from "react";
import { useAuth } from "../../contexts/AuthContext";
import { useNavigate } from "react-router-dom";
import "./CadastroLocador.css";

function interpretarErroCadastro(texto) {
    const bruto = String(texto || "").trim();
    if (!bruto) {
        return { termos: false, mensagem: "Não foi possível concluir o cadastro. Tente de novo." };
    }
    try {
        const json = JSON.parse(bruto);
        if (json && typeof json === "object") {
            const termos = json.codigo === "TERMOS_NAO_ACEITOS";
            const mensagem = typeof json.erro === "string" && json.erro.trim()
                ? json.erro
                : termos
                    ? "Aceite os Termos de Uso do locador antes de habilitar o perfil."
                    : "Não foi possível concluir o cadastro.";
            return { termos, mensagem };
        }
        if (typeof json === "string" && json.trim()) {
            return { termos: false, mensagem: json };
        }
    } catch {
        /* resposta em texto puro */
    }
    return { termos: false, mensagem: bruto };
}

export default function CadastroLocador() {
    const { usuarioLogado, marcarComoLocador, atualizarUsuario } = useAuth();
    const navigate = useNavigate();

    const [documento, setDocumento] = useState("");
    const [nomeFantasia, setNomeFantasia] = useState("");
    const [erro, setErro] = useState("");
    const [erroTermos, setErroTermos] = useState(false);
    const [loading, setLoading] = useState(false);
    const [perfilPronto, setPerfilPronto] = useState(null);

    const telefoneOk = Boolean(usuarioLogado?.telefone?.trim());
    const enderecoOk = Boolean(usuarioLogado?.endereco?.cep);

    useEffect(() => {
        if (!usuarioLogado?.id) return undefined;
        let ativo = true;
        fetch(`http://localhost:8080/api/locatarios/usuario/${usuarioLogado.id}`)
            .then((res) => {
                if (ativo) setPerfilPronto(res.ok && telefoneOk && enderecoOk);
            })
            .catch(() => {
                if (ativo) setPerfilPronto(false);
            });
        return () => {
            ativo = false;
        };
    }, [usuarioLogado, telefoneOk, enderecoOk]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setErro("");
        setErroTermos(false);
        setLoading(true);

        const payload = {
            documento: documento.replace(/\D/g, ""),
            nomeFantasia: nomeFantasia,
            usuarioId: usuarioLogado?.id,
        };

        try {
            const response = await fetch("http://localhost:8080/api/locadores", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload),
            });

            if (!response.ok) {
                const texto = await response.text();
                const lido = interpretarErroCadastro(texto);
                setErroTermos(lido.termos);
                throw new Error(lido.mensagem);
            }

            marcarComoLocador?.();
            atualizarUsuario?.();
            navigate("/locador");
        } catch (error) {
            setErro(error.message || "Não foi possível concluir o cadastro.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="cl-page">
            <div className="cl-card">
                <h2 className="cl-titulo">Torne-se um anunciante</h2>
                <p className="cl-subtitulo">
                    Preencha os dados abaixo para começar a alugar seus espaços no LocaFesta.
                </p>

                {perfilPronto === null ? (
                    <p className="cl-subtitulo">Verificando seu cadastro…</p>
                ) : !perfilPronto ? (
                    <>
                        <p className="cl-subtitulo">
                            Telefone, CPF e endereço são do cadastro da conta.
                            Complete esses dados no perfil para seguir e anunciar seus espaços.
                        </p>
                        <div className="cl-acoes">
                            <button type="button" className="cl-btn cl-btn--primario" onClick={() => navigate("/perfil")}>
                                Completar cadastro
                            </button>
                        </div>
                    </>
                ) : (
                    <>
                        {erro && (
                            <div className="cl-erro" role="alert">
                                <p>{erro}</p>
                                {erroTermos && (
                                    <button
                                        type="button"
                                        className="cl-erro-acao"
                                        onClick={() => navigate("/aceitar-termos?tipo=LOCADOR&voltar=%2Fcadastro-locador")}
                                    >
                                        Ler e aceitar os termos do locador
                                    </button>
                                )}
                            </div>
                        )}

                        <form onSubmit={handleSubmit} className="cl-form">
                            <div className="cl-campo">
                                <label htmlFor="cl-doc">CPF ou CNPJ *</label>
                                <input
                                    id="cl-doc"
                                    type="text"
                                    required
                                    maxLength="18"
                                    placeholder="Apenas números"
                                    value={documento}
                                    onChange={(e) => setDocumento(e.target.value)}
                                />
                            </div>

                            <div className="cl-campo">
                                <label htmlFor="cl-fantasia">Nome fantasia da propriedade / empresa</label>
                                <input
                                    id="cl-fantasia"
                                    type="text"
                                    maxLength="150"
                                    placeholder="Ex: Chácara Recanto Feliz (opcional)"
                                    value={nomeFantasia}
                                    onChange={(e) => setNomeFantasia(e.target.value)}
                                />
                            </div>

                            <div className="cl-acoes">
                                <button type="button" className="cl-btn cl-btn--ghost" onClick={() => navigate("/perfil")}>
                                    Cancelar
                                </button>
                                <button type="submit" className="cl-btn cl-btn--primario" disabled={loading}>
                                    {loading ? "Salvando…" : "Confirmar cadastro"}
                                </button>
                            </div>
                        </form>
                    </>
                )}
            </div>
        </div>
    );
}
