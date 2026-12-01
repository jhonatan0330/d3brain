package d3.multitenancy.application;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class TenantPendingWorkRegistry {

	private final Set<String> apiPendingTenants = ConcurrentHashMap.newKeySet();
	private final Set<String> accountPendingTenants = ConcurrentHashMap.newKeySet();

	public void markApiPending(String tenantId) {
		apiPendingTenants.add(normalizeTenant(tenantId));
	}

	public void markAccountPending(String tenantId) {
		accountPendingTenants.add(normalizeTenant(tenantId));
	}

	public boolean hasApiPending() {
		return !apiPendingTenants.isEmpty();
	}

	public boolean hasAccountPending() {
		return !accountPendingTenants.isEmpty();
	}

	public List<String> drainApiPending() {
		return drain(apiPendingTenants);
	}

	public List<String> drainAccountPending() {
		return drain(accountPendingTenants);
	}

	public void markAllApiPending(Collection<String> tenantIds) {
		markAll(apiPendingTenants, tenantIds);
	}

	public void markAllAccountPending(Collection<String> tenantIds) {
		markAll(accountPendingTenants, tenantIds);
	}

	private void markAll(Set<String> target, Collection<String> tenantIds) {
		if (tenantIds == null) {
			return;
		}
		for (String tenantId : tenantIds) {
			target.add(normalizeTenant(tenantId));
		}
	}

	private List<String> drain(Set<String> source) {
		List<String> drained = new ArrayList<>();
		Iterator<String> it = source.iterator();
		while (it.hasNext()) {
			String tenantId = it.next();
			it.remove();
			drained.add(tenantId);
		}
		return drained;
	}

	private String normalizeTenant(String tenant) {
		if (tenant == null || tenant.isBlank()) {
			return "default";
		}
		return tenant.trim().replaceAll("/+", "/").replaceAll("^/|/$", "");
	}
}
