package d3.task.domain;

import org.apache.ibatis.type.Alias;

import d3.shared.domain.SharedDataObjectFilter;

@Alias("TaskFilterDTO")
public class TaskFilterDTO extends SharedDataObjectFilter {

	private String user;

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

}
