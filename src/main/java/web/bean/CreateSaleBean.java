package web.bean;

import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.primefaces.event.SelectEvent;
import org.primefaces.model.file.UploadedFile;

import businessLogic.BLFacade;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("createSale")
@ViewScoped
public class CreateSaleBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String title;
	private String description;
	private float price;
	private Date publicationDate;
	private String sellerMail;

	private String statusSelected;
	private List<String> statusList = new ArrayList<>();

	private UploadedFile uploadedFile;

	public CreateSaleBean() {
		publicationDate = new Date();
		statusList.add("Disponible");
		statusList.add("Reservado");
		statusList.add("Vendido");
		statusSelected = statusList.get(0);
	}

	private Date trimDate(Date date) {
		if (date == null) {
			return new Date();
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}

	public String crearProducto() {
		if (title == null || title.trim().isEmpty() || description == null || description.trim().isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error: El título y la descripción son obligatorios.", null));
			return null;
		}

		if (price <= 0) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error: El precio debe ser mayor que 0.", null));
			return null;
		}

		try {
			BLFacade facade = FacadeBean.getBussinesLogic();
			int numStatus = Math.max(0, statusList.indexOf(statusSelected));
			java.io.File targetFile = convertUploadedFileToFile(uploadedFile);

			facade.createSale(title.trim(), description.trim(), numStatus, price, trimDate(publicationDate), sellerMail, targetFile);

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito: Producto creado correctamente.", null));
			return "index";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al crear: " + e.getMessage(), null));
			return null;
		}
	}

	public void onDateSelect(SelectEvent<Date> event) {
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage("Fecha escogida: " + event.getObject()));
	}

	public void listener(AjaxBehaviorEvent event) {
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage("Estado del producto cambiado a: " + statusSelected));
	}

	private java.io.File convertUploadedFileToFile(UploadedFile file) {
		if (file == null || file.getFileName() == null || file.getFileName().isBlank()) {
			return null;
		}
		try {
			// Guardamos la imagen en una carpeta persistente del proyecto.
			String originalName = Paths.get(file.getFileName()).getFileName().toString();
			String storedName = UUID.randomUUID() + "_" + originalName;
			Path uploadDirectory = Paths.get("uploads");
			Files.createDirectories(uploadDirectory);
			Path destination = uploadDirectory.resolve(storedName);
			try (java.io.InputStream input = file.getInputStream()) {
				Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
			}
			return destination.toFile();
		} catch (Exception e) {
			throw new IllegalStateException("No se pudo guardar la imagen del producto.", e);
		}
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public Date getPublicationDate() {
		return publicationDate;
	}

	public void setPublicationDate(Date publicationDate) {
		this.publicationDate = publicationDate;
	}

	public String getSellerMail() {
		return sellerMail;
	}

	public void setSellerMail(String sellerMail) {
		this.sellerMail = sellerMail;
	}

	public String getStatusSelected() {
		return statusSelected;
	}

	public void setStatusSelected(String statusSelected) {
		this.statusSelected = statusSelected;
	}

	public List<String> getStatusList() {
		return statusList;
	}

	public void setStatusList(List<String> statusList) {
		this.statusList = statusList;
	}

	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}
}
