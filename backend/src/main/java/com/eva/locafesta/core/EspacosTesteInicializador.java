package com.eva.locafesta.core;

import com.eva.locafesta.documento.DocumentoEntity;
import com.eva.locafesta.documento.DocumentoRepository;
import com.eva.locafesta.endereco.Endereco;
import com.eva.locafesta.endereco.EnderecoDTO;
import com.eva.locafesta.endereco.EnderecoRepository;
import com.eva.locafesta.endereco.GeocodingService;
import com.eva.locafesta.espaco.Espaco;
import com.eva.locafesta.espaco.EspacoAmbiente;
import com.eva.locafesta.espaco.EspacoRepository;
import com.eva.locafesta.locador.PerfilLocador;
import com.eva.locafesta.locador.PerfilLocadorRepository;
import com.eva.locafesta.usuario.Usuario;
import com.eva.locafesta.usuario.UsuarioRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Garante os espaços de teste vinculados aos locadores A e B.
 */
@Component
@Order(3)
public class EspacosTesteInicializador implements ApplicationRunner {

    private static final String LOCADOR_A_UID = "dZ1lkQfXTZXfiio36x1Vg2s8nGi1";
    private static final String LOCADOR_B_UID = "mC3bJFMCbhgr0DmkrnsExgUQaFi2";

    private static final String DOC_IMOVEL =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1793311045/DOC_IMOVEL_e13k3o.png";

    // Banheiros e piscinas reutilizáveis entre os espaços de exemplo
    private static final String BANHEIRO_1 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266253/WhatsApp_Image_2026-11-09_at_8.12.00_PM_msqx2s.jpg";
    private static final String BANHEIRO_2 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266252/WhatsApp_Image_2026-11-09_at_8.12.00_PM_1_atwrcd.jpg";
    private static final String BANHEIRO_3 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266252/WhatsApp_Image_2026-11-09_at_8.12.00_PM_2_dyrr7n.jpg";
    private static final String BANHEIRO_4 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1793311043/Banheiro1_u4rwfb.jpg";
    private static final String BANHEIRO_5 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267090/WhatsApp_Image_2026-11-09_at_8.22.30_PM_2_slfdyx.jpg";

    private static final String PISCINA_1 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266747/WhatsApp_Image_2026-11-09_at_8.22.24_PM_pbjow7.jpg";
    private static final String PISCINA_2 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266747/WhatsApp_Image_2026-11-09_at_8.22.21_PM_3_gyt75w.jpg";
    private static final String PISCINA_3 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266748/WhatsApp_Image_2026-11-09_at_8.22.21_PM_1_olddmd.jpg";
    private static final String PISCINA_4 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266748/WhatsApp_Image_2026-11-09_at_8.22.21_PM_2_tqnuxc.jpg";
    private static final String PISCINA_5 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267093/WhatsApp_Image_2026-11-09_at_8.22.29_PM_1_u4ekze.jpg";
    private static final String PISCINA_6 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267092/WhatsApp_Image_2026-11-09_at_8.22.29_PM_2_ceqvxw.jpg";
    private static final String PISCINA_7 =
            "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267092/WhatsApp_Image_2026-11-09_at_8.22.30_PM_cfzdsm.jpg";

    private record AmbienteSeed(String titulo, String descricao, List<String> imagens) {}

    private record EspacoSeed(
            String locadorUid,
            String titulo,
            String descricao,
            BigDecimal valorDiaria,
            BigDecimal valorMeioPeriodo,
            int capacidade,
            String fotoCapa,
            Endereco endereco,
            List<AmbienteSeed> ambientes,
            List<String> titulosAnteriores
    ) {}

    private final UsuarioRepository usuarioRepository;
    private final PerfilLocadorRepository perfilLocadorRepository;
    private final EspacoRepository espacoRepository;
    private final EnderecoRepository enderecoRepository;
    private final DocumentoRepository documentoRepository;
    private final GeocodingService geocodingService;

    public EspacosTesteInicializador(
            UsuarioRepository usuarioRepository,
            PerfilLocadorRepository perfilLocadorRepository,
            EspacoRepository espacoRepository,
            EnderecoRepository enderecoRepository,
            DocumentoRepository documentoRepository,
            GeocodingService geocodingService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.perfilLocadorRepository = perfilLocadorRepository;
        this.espacoRepository = espacoRepository;
        this.enderecoRepository = enderecoRepository;
        this.documentoRepository = documentoRepository;
        this.geocodingService = geocodingService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (EspacoSeed seed : espacos()) {
            garantirEspaco(seed);
        }
    }

    private List<EspacoSeed> espacos() {
        return List.of(
                // --- espaços originais de teste ---
                new EspacoSeed(
                        LOCADOR_A_UID,
                        "Espaço Villa das Palmeiras",
                        "Rooftop na Avenida Paulista para eventos. Área ampla com churrasqueira, "
                                + "ideal para confraternizações e celebrações.",
                        new BigDecimal("1200.00"),
                        new BigDecimal("700.00"),
                        120,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1793311042/Sitio1_fli3yc.jpg",
                        endereco("01310-922", "Avenida Paulista", "1804", "Bela Vista", "São Paulo", "SP"),
                        List.of(
                                ambiente("Cômodo A", "Área principal do sítio, ampla e ventilada.",
                                        List.of("https://res.cloudinary.com/dk7bgyams/image/upload/v1793311042/Sitio1_fli3yc.jpg")),
                                ambiente("Cômodo B", "Espaço gourmet com churrasqueira.",
                                        List.of("https://res.cloudinary.com/dk7bgyams/image/upload/v1793232206/churrasqueira_tgnrfc.jpg")),
                                ambiente("Cômodo C", "Área externa complementar para churrasco e convivência.",
                                        List.of("https://res.cloudinary.com/dk7bgyams/image/upload/v1792719755/churrasqueira_ggvk0y.webp"))
                        ),
                        List.of("Local A")
                ),
                new EspacoSeed(
                        LOCADOR_B_UID,
                        "Salão Jardim das Acácias",
                        "Espaço de teste aconchegante para eventos menores, "
                                + "com ambientes bem iluminados e área de banheiro.",
                        new BigDecimal("950.00"),
                        new BigDecimal("550.00"),
                        80,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1793234024/teste_qy2pak.png",
                        endereco("20071-900", "Avenida Presidente Vargas", "730", "Centro", "Rio de Janeiro", "RJ"),
                        List.of(
                                ambiente("Cômodo 1", "Ambiente principal do espaço.",
                                        List.of("https://res.cloudinary.com/dk7bgyams/image/upload/v1793234024/teste_qy2pak.png")),
                                ambiente("Cômodo 2", "Banheiro completo do espaço.",
                                        List.of(BANHEIRO_4))
                        ),
                        List.of("Local B")
                ),

                // --- espaço 1: eventos corporativos ---
                new EspacoSeed(
                        LOCADOR_A_UID,
                        "Salão Horizonte Corporativo",
                        "Espaço amplo para eventos corporativos, treinamentos e confraternizações "
                                + "empresariais, com iluminação profissional e áreas de apoio.",
                        new BigDecimal("1800.00"),
                        new BigDecimal("1100.00"),
                        150,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266080/WhatsApp_Image_2026-10-27_at_9.13.25_PM_1_i3hvph.jpg",
                        endereco("30170-008", "Avenida Álvares Cabral", "1605", "Santo Agostinho", "Belo Horizonte", "MG"),
                        List.of(
                                ambiente("Cômodo A", "Salão principal para palestras e networking.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266080/WhatsApp_Image_2026-10-27_at_9.13.25_PM_1_i3hvph.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266096/WhatsApp_Image_2026-10-27_at_9.13.25_PM_pllidi.jpg"
                                        )),
                                ambiente("Cômodo B", "Área de apoio e sanitários para convidados.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266096/WhatsApp_Image_2026-10-27_at_9.13.26_PM_1_oponij.jpg",
                                                BANHEIRO_1
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 2: festa infantil ---
                new EspacoSeed(
                        LOCADOR_B_UID,
                        "Recanto Kids Alegria",
                        "Salão de festa pensado para festas infantis, com área colorida, "
                                + "espaço para brincadeiras e apoio aos pais.",
                        new BigDecimal("900.00"),
                        new BigDecimal("520.00"),
                        60,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794265899/WhatsApp_Image_2026-10-27_at_9.04.48_PM_tjty6w.jpg",
                        endereco("80530-914", "Avenida Cândido de Abreu", "344", "Centro Cívico", "Curitiba", "PR"),
                        List.of(
                                ambiente("Cômodo A", "Salão principal da festa infantil.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794265899/WhatsApp_Image_2026-10-27_at_9.04.48_PM_tjty6w.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794265899/WhatsApp_Image_2026-10-27_at_9.04.48_PM_1_q03kir.jpg"
                                        )),
                                ambiente("Cômodo B", "Área de apoio e banheiro infantil.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794265899/WhatsApp_Image_2026-10-27_at_9.04.47_PM_c3x8vs.jpg",
                                                BANHEIRO_2
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 3: sítio ---
                new EspacoSeed(
                        LOCADOR_A_UID,
                        "Sítio Bela Vista",
                        "Sítio amplo com área verde, churrasqueira e piscina, "
                                + "ideal para confraternizações em família.",
                        new BigDecimal("1400.00"),
                        new BigDecimal("850.00"),
                        100,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266247/WhatsApp_Image_2026-11-09_at_8.12.06_PM_1_uxtzkm.jpg",
                        endereco("60140-061", "Avenida Heráclito Graça", "273", "Centro", "Fortaleza", "CE"),
                        List.of(
                                ambiente("Cômodo A", "Área coberta e salão principal do sítio.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266247/WhatsApp_Image_2026-11-09_at_8.12.06_PM_1_uxtzkm.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266248/WhatsApp_Image_2026-11-09_at_8.12.05_PM_4_sebtre.jpg"
                                        )),
                                ambiente("Cômodo B", "Área externa com piscina e banheiro.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266249/WhatsApp_Image_2026-11-09_at_8.12.05_PM_2_bebcuo.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266251/WhatsApp_Image_2026-11-09_at_8.12.04_PM_fgwajx.jpg",
                                                PISCINA_1,
                                                BANHEIRO_3
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 4: sítio ---
                new EspacoSeed(
                        LOCADOR_B_UID,
                        "Sítio Encanto Verde",
                        "Sítio arborizado com gramado amplo e áreas para lazer, "
                                + "perfeito para eventos ao ar livre.",
                        new BigDecimal("1300.00"),
                        new BigDecimal("780.00"),
                        90,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266249/WhatsApp_Image_2026-11-09_at_8.12.05_PM_3_tnhzkr.jpg",
                        endereco("90010-190", "Rua 7 de Setembro", "586", "Centro", "Porto Alegre", "RS"),
                        List.of(
                                ambiente("Cômodo A", "Casa principal e área de convivência.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266249/WhatsApp_Image_2026-11-09_at_8.12.05_PM_3_tnhzkr.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266249/WhatsApp_Image_2026-11-09_at_8.12.05_PM_1_gd1fzs.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266250/WhatsApp_Image_2026-11-09_at_8.12.05_PM_a3vfsw.jpg"
                                        )),
                                ambiente("Cômodo B", "Área externa, piscina e sanitários.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266250/WhatsApp_Image_2026-11-09_at_8.12.04_PM_1_kbgg14.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266250/WhatsApp_Image_2026-11-09_at_8.12.04_PM_3_fx1yo9.jpg",
                                                PISCINA_2,
                                                BANHEIRO_4
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 5: chácara ---
                new EspacoSeed(
                        LOCADOR_A_UID,
                        "Chácara Sol Nascente",
                        "Chácara com quintal amplo, área gourmet e piscina, "
                                + "ótima para aniversários e churrascos.",
                        new BigDecimal("1100.00"),
                        new BigDecimal("650.00"),
                        70,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266250/WhatsApp_Image_2026-11-09_at_8.12.04_PM_2_y21mrr.jpg",
                        endereco("50040-090", "Rua da Aurora", "1259", "Santo Amaro", "Recife", "PE"),
                        List.of(
                                ambiente("Cômodo A", "Área principal e varanda da chácara.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266250/WhatsApp_Image_2026-11-09_at_8.12.04_PM_2_y21mrr.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266251/WhatsApp_Image_2026-11-09_at_8.12.00_PM_4_cl64wi.jpg"
                                        )),
                                ambiente("Cômodo B", "Piscina, área de lazer e banheiro.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266252/WhatsApp_Image_2026-11-09_at_8.12.00_PM_3_q2znw5.jpg",
                                                PISCINA_3,
                                                BANHEIRO_5
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 6: sítio ---
                new EspacoSeed(
                        LOCADOR_B_UID,
                        "Sítio Águas Claras",
                        "Sítio com lago, área verde e estrutura completa para "
                                + "festas de dia inteiro.",
                        new BigDecimal("1600.00"),
                        new BigDecimal("950.00"),
                        120,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266878/WhatsApp_Image_2026-11-09_at_8.22.27_PM_1_uq7wyi.jpg",
                        endereco("41745-001", "Primeira Avenida", "160", "Centro Administrativo", "Salvador", "BA"),
                        List.of(
                                ambiente("Cômodo A", "Salão e área coberta do sítio.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266878/WhatsApp_Image_2026-11-09_at_8.22.27_PM_1_uq7wyi.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266879/WhatsApp_Image_2026-11-09_at_8.22.27_PM_wtep3b.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266879/WhatsApp_Image_2026-11-09_at_8.22.26_PM_4_dypquu.jpg"
                                        )),
                                ambiente("Cômodo B", "Área externa com piscina e banheiro.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266879/WhatsApp_Image_2026-11-09_at_8.22.26_PM_3_fhuuac.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266880/WhatsApp_Image_2026-11-09_at_8.22.26_PM_2_fggae2.jpg",
                                                PISCINA_4,
                                                BANHEIRO_1
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 7: sítio ---
                new EspacoSeed(
                        LOCADOR_A_UID,
                        "Sítio Recanto do Cedro",
                        "Sítio arborizado com diversos ambientes para convivência, "
                                + "churrasco e piscina.",
                        new BigDecimal("1500.00"),
                        new BigDecimal("900.00"),
                        110,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266880/WhatsApp_Image_2026-11-09_at_8.22.26_PM_1_akqjyt.jpg",
                        endereco("66010-020", "Boulevard Castilhos França", "708", "Campina", "Belém", "PA"),
                        List.of(
                                ambiente("Cômodo A", "Casa sede e salão principal.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266880/WhatsApp_Image_2026-11-09_at_8.22.26_PM_1_akqjyt.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266881/WhatsApp_Image_2026-11-09_at_8.22.26_PM_wmcc78.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266881/WhatsApp_Image_2026-11-09_at_8.22.25_PM_2_nngbcs.jpg"
                                        )),
                                ambiente("Cômodo B", "Área de lazer, piscina e banheiros.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266882/WhatsApp_Image_2026-11-09_at_8.22.25_PM_1_mudqvd.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266882/WhatsApp_Image_2026-11-09_at_8.22.25_PM_swed4w.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794266883/WhatsApp_Image_2026-11-09_at_8.22.24_PM_1_el5t4g.jpg",
                                                PISCINA_5,
                                                BANHEIRO_2
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 8: sítio ---
                new EspacoSeed(
                        LOCADOR_B_UID,
                        "Sítio Serra Dourada",
                        "Sítio com vista ampla, gramado e estrutura completa para "
                                + "festas e retiros em grupo.",
                        new BigDecimal("1700.00"),
                        new BigDecimal("1000.00"),
                        130,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267094/WhatsApp_Image_2026-11-09_at_8.22.25_PM_3_ozoy0o.jpg",
                        endereco("20090-001", "Avenida Rio Branco", "30", "Centro", "Rio de Janeiro", "RJ"),
                        List.of(
                                ambiente("Cômodo A", "Salão e área interna principal.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267094/WhatsApp_Image_2026-11-09_at_8.22.25_PM_3_ozoy0o.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267093/WhatsApp_Image_2026-11-09_at_8.22.29_PM_tpi50p.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267091/WhatsApp_Image_2026-11-09_at_8.22.30_PM_1_gkrsrw.jpg"
                                        )),
                                ambiente("Cômodo B", "Área externa com piscina e banheiro.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267090/WhatsApp_Image_2026-11-09_at_8.22.30_PM_3_ypl6j0.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267089/WhatsApp_Image_2026-11-09_at_8.22.31_PM_aewpvt.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267087/WhatsApp_Image_2026-11-09_at_8.22.32_PM_gusgs1.jpg",
                                                PISCINA_6,
                                                BANHEIRO_3
                                        ))
                        ),
                        List.of()
                ),

                // --- espaço 9: sítio ---
                new EspacoSeed(
                        LOCADOR_A_UID,
                        "Sítio Vale Florido",
                        "Sítio acolhedor com jardins, área de convivência e piscina, "
                                + "ideal para celebrações intimistas.",
                        new BigDecimal("1250.00"),
                        new BigDecimal("720.00"),
                        85,
                        "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267089/WhatsApp_Image_2026-11-09_at_8.22.31_PM_1_ovzzqx.jpg",
                        endereco("60130-240", "Avenida Pontes Vieira", "832", "São João do Tauape", "Fortaleza", "CE"),
                        List.of(
                                ambiente("Cômodo A", "Área principal e jardim do sítio.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267089/WhatsApp_Image_2026-11-09_at_8.22.31_PM_1_ovzzqx.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267088/WhatsApp_Image_2026-11-09_at_8.22.31_PM_2_lgvgaj.jpg"
                                        )),
                                ambiente("Cômodo B", "Área de lazer com piscina e banheiro.",
                                        List.of(
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267087/WhatsApp_Image_2026-11-09_at_8.22.31_PM_3_xul9ex.jpg",
                                                "https://res.cloudinary.com/dk7bgyams/image/upload/v1794267085/WhatsApp_Image_2026-11-09_at_8.22.32_PM_2_rnjntv.jpg",
                                                PISCINA_7,
                                                BANHEIRO_5
                                        ))
                        ),
                        List.of()
                )
        );
    }

    private static AmbienteSeed ambiente(String titulo, String descricao, List<String> imagens) {
        return new AmbienteSeed(titulo, descricao, imagens);
    }

    private static Endereco endereco(
            String cep, String logradouro, String numero, String bairro,
            String cidade, String estado
    ) {
        return Endereco.builder()
                .cep(cep)
                .logradouro(logradouro)
                .numero(numero)
                .bairro(bairro)
                .cidade(cidade)
                .estado(estado)
                .build();
    }

    private void garantirEspaco(EspacoSeed seed) {
        Usuario usuario = usuarioRepository.findByFirebaseUid(seed.locadorUid()).orElse(null);
        if (usuario == null) {
            return;
        }

        PerfilLocador locador = perfilLocadorRepository.findByUsuarioId(usuario.getId()).orElse(null);
        if (locador == null) {
            return;
        }

        List<String> nomes = new ArrayList<>();
        nomes.add(seed.titulo());
        if (seed.titulosAnteriores() != null) {
            nomes.addAll(seed.titulosAnteriores());
        }
        Espaco existente = espacoRepository.findByLocadorId(locador.getId()).stream()
                .filter(espaco -> nomes.stream().anyMatch(nome -> nome.equalsIgnoreCase(espaco.getTitulo())))
                .findFirst()
                .orElse(null);
        if (existente != null) {
            if (!seed.titulo().equals(existente.getTitulo())) {
                existente.setTitulo(seed.titulo());
            }
            if (seed.descricao() != null && !seed.descricao().equals(existente.getDescricao())) {
                existente.setDescricao(seed.descricao());
            }
            Endereco enderecoAtual = existente.getEndereco() != null ? existente.getEndereco() : new Endereco();
            aplicarEndereco(enderecoAtual, seed.endereco());
            existente.setEndereco(enderecoRepository.save(enderecoAtual));
            espacoRepository.save(existente);
            return;
        }

        Endereco endereco = enderecoRepository.save(aplicarEndereco(seed.endereco(), seed.endereco()));

        Espaco espaco = Espaco.builder()
                .locador(locador)
                .endereco(endereco)
                .titulo(seed.titulo())
                .descricao(seed.descricao())
                .valorDiaria(seed.valorDiaria())
                .valorMeioPeriodo(seed.valorMeioPeriodo())
                .capacidadePessoas(seed.capacidade())
                .horarioAbertura(LocalTime.of(8, 0))
                .horarioFechamento(LocalTime.of(23, 0))
                .permiteMeioPeriodo(true)
                .permitePeriodoIntegral(true)
                .permiteHorarioPersonalizado(false)
                .aprovacaoInstantanea(false)
                .intervaloLimpezaMin(60)
                .antecedenciaMinimaDias(1)
                .prazoCancelamentoDias(2)
                .fotoCapaUrl(seed.fotoCapa())
                .statusAprovacao("APROVADO")
                .ativo(true)
                .notaMedia(null)
                .quantidadeAvaliacoes(0)
                .build();

        List<EspacoAmbiente> ambientes = new ArrayList<>();
        for (AmbienteSeed ambiente : seed.ambientes()) {
            ambientes.add(EspacoAmbiente.builder()
                    .espaco(espaco)
                    .titulo(ambiente.titulo())
                    .descricao(ambiente.descricao())
                    .imagensUrls(new ArrayList<>(ambiente.imagens()))
                    .build());
        }
        espaco.setAmbientes(ambientes);

        Espaco salvo = espacoRepository.save(espaco);
        garantirDocumentoImovel(salvo);
    }

    private Endereco aplicarEndereco(Endereco destino, Endereco origem) {
        boolean mesmoLugar = destino.getId() != null
                && origem.getLogradouro().equalsIgnoreCase(String.valueOf(destino.getLogradouro()))
                && origem.getNumero().equals(destino.getNumero())
                && origem.getCidade().equalsIgnoreCase(String.valueOf(destino.getCidade()))
                && destino.getLatitude() != null
                && destino.getLongitude() != null;
        destino.setCep(origem.getCep());
        destino.setLogradouro(origem.getLogradouro());
        destino.setNumero(origem.getNumero());
        destino.setBairro(origem.getBairro());
        destino.setCidade(origem.getCidade());
        destino.setEstado(origem.getEstado());
        if (mesmoLugar) {
            return destino;
        }
        destino.setLatitude(null);
        destino.setLongitude(null);
        EnderecoDTO dto = EnderecoDTO.builder()
                .cep(origem.getCep())
                .logradouro(origem.getLogradouro())
                .numero(origem.getNumero())
                .bairro(origem.getBairro())
                .cidade(origem.getCidade())
                .estado(origem.getEstado())
                .build();
        geocodingService.preencherCoordenadas(dto);
        destino.setLatitude(dto.getLatitude());
        destino.setLongitude(dto.getLongitude());
        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (destino.getLatitude() == null) {
            System.out.println("[espacos-teste] Sem coordenada para " + origem.getLogradouro() + ", " + origem.getCidade());
        }
        return destino;
    }

    private void garantirDocumentoImovel(Espaco espaco) {
        if (documentoRepository.existsByEspacoIdAndTipoDocumento(espaco.getId(), "IPTU")) {
            return;
        }

        documentoRepository.save(DocumentoEntity.builder()
                .tipoDocumento("IPTU")
                .categoria("ESPACO")
                .espaco(espaco)
                .nomeArquivo("DOC_IMOVEL.png")
                .arquivoUrl(DOC_IMOVEL)
                .status("APROVADO")
                .dataAnalise(LocalDateTime.now())
                .observacao("Documento de teste do imóvel gerado automaticamente")
                .build());
    }
}
