package d3.accounting.application.base;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.apache.ibatis.binding.BindingException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import d3.accounting.domain.AccountRecordDTO;
import d3.accounting.domain.AccountRecordFilterDTO;
import d3.accounting.infrastructure.AccountRecordMapper;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;

@Service("AccountRecordAccountingService")
public class AccountRecordService {

	private final AccountRecordMapper mapper;

	public AccountRecordService(@Lazy AccountRecordMapper mapper) {
		this.mapper = mapper;
	}

	public AccountRecordDTO getById(String id) throws ServerException {
		if (id == null)
			throw new ServerException("La llave del DTO se encuentra vacia. AccountRecord");
		AccountRecordFilterDTO dto = new AccountRecordFilterDTO();
		dto.setKey(id);
		return mapper.getOne(dto);
	}

	public AccountRecordDTO getOne(AccountRecordFilterDTO dto) throws ServerException {
		try {
			return mapper.getOne(dto);
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause().getMessage());
		}
	}

	public List<AccountRecordDTO> getMany(AccountRecordFilterDTO dto) throws ServerException {
		if (dto.getStartRow() == null)
			dto.setStartRow(0);
		if (dto.getEndRow() == null || dto.getEndRow() == 0)
			dto.setEndRow(200);
		try {
			return mapper.getMany(dto);
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
		}
	}

	public List<AccountRecordDTO> getByIndicatorAndPeriod(String indicatorKey, String period) throws ServerException {
		if (indicatorKey == null || indicatorKey.trim().isEmpty())
			throw new ServerException("No se identifica el indicador");
		AccountRecordFilterDTO filter = new AccountRecordFilterDTO();
		filter.setAccount(indicatorKey);
		filter.setState(SharedConstants.STATE_ACTIVE);
		filter.setStartRow(0);
		filter.setEndRow(500);
		this.applyPeriodFilter(filter, period);
		return this.getMany(filter);
	}

	private void applyPeriodFilter(AccountRecordFilterDTO filter, String period) throws ServerException {
		if (period == null || period.trim().isEmpty() || "0".equals(period.trim()))
			return;
		String value = period.trim();
		try {
			if (value.matches("\\d{4}")) {
				Date start = new SimpleDateFormat("yyyy-MM-dd").parse(value + "-01-01");
				filter.setFactDateMin(start);
				filter.setFactDateMax(this.add(start, Calendar.YEAR, 1));
				return;
			}
			if (value.matches("\\d{4}-\\d{2}")) {
				Date start = new SimpleDateFormat("yyyy-MM-dd").parse(value + "-01");
				filter.setFactDateMin(start);
				filter.setFactDateMax(this.add(start, Calendar.MONTH, 1));
				return;
			}
			if (value.matches("\\d{4}-\\d{2}-\\d{2}")) {
				Date start = new SimpleDateFormat("yyyy-MM-dd").parse(value);
				filter.setFactDateMin(start);
				filter.setFactDateMax(this.add(start, Calendar.DATE, 1));
				return;
			}
		} catch (ParseException e) {
			throw new ServerException("Periodo inválido: " + value);
		}
		throw new ServerException("Periodo inválido: " + value);
	}

	private Date add(Date date, int field, int amount) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(field, amount);
		return calendar.getTime();
	}

	public int count(AccountRecordFilterDTO dto) throws ServerException {
		try {
			return mapper.count(dto);
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
		}
	}

	public void save(AccountRecordDTO dto) throws ServerException {
		dto.setKey(UUID.randomUUID().toString().replaceAll("-", ""));
		try {
			mapper.insert(dto);
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause().getMessage());
		}
	}

	public void update(AccountRecordDTO dto) throws ServerException {
		try {
			mapper.update(dto);
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause().getMessage());
		}
	}

	public AccountRecordDTO delete(String id) throws ServerException {
		AccountRecordDTO dto = getById(id);
		if (dto == null)
			throw new ServerException("No se identifica el objeto a inactivar");
		if (dto.getState().compareTo(SharedConstants.STATE_INACTIVE) == 0)
			throw new ServerException("Este objeto ya se encuentra inactivo");
		dto.setState(SharedConstants.STATE_INACTIVE);
		try {
			mapper.update(dto);
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause().getMessage());
		}
		return dto;
	}

}