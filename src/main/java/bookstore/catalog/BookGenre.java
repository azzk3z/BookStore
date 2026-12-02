package bookstore.catalog;

public enum BookGenre {

	VAN_HOC("Văn học", "literature.jpg"),
	KY_NANG("Kỹ năng", "skills.jpg"),
	KINH_TE("Kinh tế", "business.jpg"),
	KHOA_HOC("Khoa học", "science.jpg"),
	THIEU_NHI("Thiếu nhi", "children.jpg"),
	CONG_NGHE("Công nghệ", "technology.jpg");

	private final String label;
	private final String cover;

	BookGenre(String label, String cover) {
		this.label = label;
		this.cover = cover;
	}

	public String getLabel() {
		return label;
	}

	public String getCover() {
		return cover;
	}
}
