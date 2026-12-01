package d3;

import java.util.Date;
import java.util.List;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import d3.accounting.application.StackAccountProccessService;
import d3.authentication.application.UsuarioSesionSvc;
import d3.authentication.infrastructure.SessionFilter;
import d3.multitenancy.application.TenantIteratorService;
import d3.multitenancy.application.TenantPendingWorkRegistry;
import d3.process.application.ProcesoTransicionAutomaticaSvc;
import d3.report.ReporteServlet;
import d3.report.application.ReporteBaseSvc;
import d3.shared.application.BlankToNullStringDeserializer;
import d3.shared.application.SessionContext;
import d3.shared.application.SharedTokenService;
import d3.usage.application.ConsumoUnidadProcesoService;
import d3.webservice.application.MailReleaseMessageQueueService;
import d3.webservice.application.WebServiceEjecucionSvc;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServlet;

@Configuration
@EnableTransactionManagement
@EnableScheduling
@ConfigurationPropertiesScan
@MapperScan(basePackages = {
		"d3.*.infrastructure" }, annotationClass = D3SqlConnMapper.class, sqlSessionFactoryRef = "sqlSessionFactory")
public class D3Configuration {

	private final Environment env;

	private MailReleaseMessageQueueService releaseQueueService;
	private ProcesoTransicionAutomaticaSvc transicionservice;
	private WebServiceEjecucionSvc apiService;
	private StackAccountProccessService accountService;
	private ReporteBaseSvc reporteBaseService;
	private final SharedTokenService sharedTokenService;

	private final TenantIteratorService tenantIteratorService;
	private final TenantPendingWorkRegistry pendingWorkRegistry;
	private final AutowireCapableBeanFactory beanFactory;

	private final ConsumoUnidadProcesoService consumoProcesoService;
	private final UsuarioSesionSvc autenticacionService;

	public D3Configuration(@Lazy MailReleaseMessageQueueService mail, @Lazy ProcesoTransicionAutomaticaSvc auto,
			@Lazy WebServiceEjecucionSvc apis, @Lazy ReporteBaseSvc report, @Lazy StackAccountProccessService stack,
			Environment env, @Lazy TenantIteratorService tenantIteratorService,
			@Lazy TenantPendingWorkRegistry pendingWorkRegistry, AutowireCapableBeanFactory beanFactory,
			@Lazy ConsumoUnidadProcesoService consumoProcesoService, SharedTokenService sharedTokenService,
			@Lazy UsuarioSesionSvc autenticacionService) {
		this.releaseQueueService = mail;
		this.transicionservice = auto;
		this.apiService = apis;
		this.reporteBaseService = report;
		this.accountService = stack;
		this.env = env;
		this.tenantIteratorService = tenantIteratorService;
		this.pendingWorkRegistry = pendingWorkRegistry;
		this.beanFactory = beanFactory;
		this.consumoProcesoService = consumoProcesoService;
		this.sharedTokenService = sharedTokenService;
		this.autenticacionService = autenticacionService;
	}

	@PostConstruct
	public void initPendingWorkRegistry() {
		long start = System.currentTimeMillis();
		System.out.println("******* [CRON-PENDING-INIT] inicio validacion BD ***" + new Date());
		if ("true".equals(env.getProperty("cron.api"))) {
			tenantIteratorService.executeForAllTenants(tenantId -> {
				try {
					if (apiService.hasPendingTransactions())
						pendingWorkRegistry.markApiPending(tenantId);
				} catch (Exception e) {
					System.err.println("[CRON-PENDING-INIT] Error verificando APIs pendientes en tenant=" + tenantId + ": "
							+ e.getMessage());
					pendingWorkRegistry.markApiPending(tenantId);
				}
			});
		}
		if ("true".equals(env.getProperty("cron.account"))) {
			tenantIteratorService.executeForAllTenants(tenantId -> {
				try {
					if (accountService.hasPendingStack())
						pendingWorkRegistry.markAccountPending(tenantId);
				} catch (Exception e) {
					System.err.println("[CRON-PENDING-INIT] Error verificando acumuladores pendientes en tenant=" + tenantId
							+ ": " + e.getMessage());
					pendingWorkRegistry.markAccountPending(tenantId);
				}
			});
		}
		System.out.println("******* [CRON-PENDING-INIT] fin duracionMs=" + (System.currentTimeMillis() - start)
				+ " apiPending=" + pendingWorkRegistry.hasApiPending() + " accountPending="
				+ pendingWorkRegistry.hasAccountPending() + " ***" + new Date());
	}

	@Bean(name = "sqlSessionFactory")
	SqlSessionFactory sqlSessionFactory(@Qualifier("dataSource") DataSource dataSource) throws Exception {
		SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
		factoryBean.setDataSource(dataSource);
		factoryBean.setTypeAliasesPackage("d3.*.domain");// Specify base package
		factoryBean
				.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:/d3/*/*.xml"));//
		return factoryBean.getObject();
	}

	@Scheduled(fixedDelayString = "${cron.fixedDelayMail}")
	public void sendMail() {

		if (!"true".equals(env.getProperty("cron.enabled")))
			return;
		tenantIteratorService.executeForAllTenants(tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));

				System.out.println("******* CORREOS tenant=" + tenantId + " (" + releaseQueueService.call() + ") ***"
						+ new Date());
			} finally {
				SessionContext.clear();
			}
		});

	}

	@Scheduled(fixedDelayString = "${cron.fixedDelayTask}")
	public void sendTemporizer() {

		if (!"true".equals(env.getProperty("cron.task")))
			return;
		tenantIteratorService.executeForAllTenants(tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));

				System.out.println("*******TAREAS tenant=" + tenantId + " ("
						+ transicionservice.lanzarTransaccionesTemporizadas() + ") ***" + new Date());
				System.out.println("*******TAREAS PROGRAMADAS tenant=" + tenantId + " ("
						+ transicionservice.programateAll() + ") ***" + new Date());
			} finally {
				SessionContext.clear();
			}
		});

	}

	@Scheduled(fixedDelayString = "${cron.fixedDelayApi}")
	public void sendAPI() {
		if (!"true".equals(env.getProperty("cron.api")) || !pendingWorkRegistry.hasApiPending())
			return;
		long start = System.currentTimeMillis();
		List<String> tenants = pendingWorkRegistry.drainApiPending();
		System.out.println("******* [CRON-API] inicio tenants=" + tenants.size() + " ***" + new Date());
		tenantIteratorService.executeForTenants(tenants, tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));
				int pending = apiService.apiToTransaction();
				System.out.println("******* [CRON-API] tenant=" + tenantId + " pending=" + pending + " ***" + new Date());
				if (pending > 0)
					pendingWorkRegistry.markApiPending(tenantId);
			} catch (Exception e) {
				pendingWorkRegistry.markApiPending(tenantId);
				throw e;
			} finally {
				SessionContext.clear();
			}
		});
		System.out.println("******* [CRON-API] fin duracionMs=" + (System.currentTimeMillis() - start) + " ***" + new Date());

	}

	@Scheduled(fixedDelayString = "${cron.fixedDelayAccount}")
	public void sendAccount() {
		if (!"true".equals(env.getProperty("cron.account")) || !pendingWorkRegistry.hasAccountPending())
			return;
		long start = System.currentTimeMillis();
		List<String> tenants = pendingWorkRegistry.drainAccountPending();
		System.out.println("******* [CRON-ACCOUNT] inicio tenants=" + tenants.size() + " ***" + new Date());
		tenantIteratorService.executeForTenants(tenants, tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));
				int pending = accountService.call();
				System.out.println("******* [CRON-ACCOUNT] tenant=" + tenantId + " pending=" + pending + " ***" + new Date());
				if (pending > 0)
					pendingWorkRegistry.markAccountPending(tenantId);
			} catch (Exception e) {
				pendingWorkRegistry.markAccountPending(tenantId);
				throw e;
			} finally {
				SessionContext.clear();
			}
		});
		System.out.println("******* [CRON-ACCOUNT] fin duracionMs=" + (System.currentTimeMillis() - start) + " ***" + new Date());

	}



	@Scheduled(cron = "${cron.cronHistorico}")
	public void sendHistorico() {
		if (!"true".equals(env.getProperty("cron.historico")))
			return;
		tenantIteratorService.executeForAllTenants(tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));
				System.out.println("******* HISTORICO tenant=" + tenantId + " ("
						+ transicionservice.moverDatosHistoricos() + ") ***" + new Date());
			} finally {
				SessionContext.clear();
			}
		});

	}

	@Scheduled(cron = "${cron.cronConsumo}")
	public void sendConsumo() {
		if (!"true".equals(env.getProperty("cron.consumo")))
			return;
		tenantIteratorService.executeForAllTenants(tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));
				System.out.println("******* CONSUMO UNIDADES tenant=" + tenantId + " ("
						+ consumoProcesoService.procesarConsumoHorario() + ") ***" + new Date());
			} finally {
				SessionContext.clear();
			}
		});

	}

	@Scheduled(cron = "${cron.cronDiario}")
	public void sendConsumoDiario() {
		if (!"true".equals(env.getProperty("cron.diario")))
			return;
		tenantIteratorService.executeForAllTenants(tenantId -> {
			try {
				String token = autenticacionService.generateAdministratorToken().getLlaveTabla();
				SessionContext.setCurrent(autenticacionService.getUserToken(token));
				System.out.println("******* CONSUMO DIARIO tenant=" + tenantId + " ("
						+ consumoProcesoService.procesarIncrementoDiario() + ") ***" + new Date());
			} finally {
				SessionContext.clear();
			}
		});
	}

	@Bean
	ServletRegistrationBean<HttpServlet> reporteServlet() {
		ServletRegistrationBean<HttpServlet> servRegBean = new ServletRegistrationBean<>();
		final ReporteServlet servlet = new ReporteServlet(reporteBaseService, sharedTokenService);
		beanFactory.autowireBean(servlet);
		servRegBean.setServlet(servlet);
		servRegBean.addUrlMappings("/reporte/*", "/r/*");
		servRegBean.setLoadOnStartup(1);
		return servRegBean;
	}

	@Bean
	SessionFilter sessionFilter(@Lazy SharedTokenService sharedTokenService) {
		return new SessionFilter(sharedTokenService);
	}

	@Bean
	FilterRegistrationBean<SessionFilter> sessionFilterRegistration(SessionFilter sessionFilter) {
		FilterRegistrationBean<SessionFilter> reg = new FilterRegistrationBean<>();
		reg.setFilter(sessionFilter);
		reg.addUrlPatterns("/*");
		reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 11);
		return reg;
	}

	@Bean
	Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
		return builder -> builder.deserializerByType(String.class, new BlankToNullStringDeserializer());
	}

}