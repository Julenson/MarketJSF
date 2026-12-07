package web.bean;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.primefaces.model.file.UploadedFile;

import businessLogic.BLFacade;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import modelo.JPAUtil;
import modelo.dominio.Seller;

@Named("createSale")
@ViewScoped
public class CreateSaleBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private SessionBean sessionBean;

    private String title;
    private String description;
    private float price;
    private Date publicationDate;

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
            return null;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        return cal.getTime();
    }

    public void onDateSelect(AjaxBehaviorEvent event) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (publicationDate != null) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_INFO,
                    "Fecha seleccionada: " + publicationDate,
                    null));
        }
    }

    public void listener(AjaxBehaviorEvent event) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(
                FacesMessage.SEVERITY_INFO,
                "Estado seleccionado: " + statusSelected,
                null));
    }

    public String crearProducto() {
        FacesContext context = FacesContext.getCurrentInstance();
        ExternalContext externalContext = context.getExternalContext();

        try {
            Object correoSesion = externalContext.getSessionMap().get("usuarioCorreo");

            if (correoSesion == null) {
                externalContext.getFlash().setKeepMessages(true);
                context.addMessage(null,
                        new FacesMessage(
                                FacesMessage.SEVERITY_ERROR,
                                "Debes iniciar sesión para publicar productos.",
                                null));

                return "Login?faces-redirect=true";
            }

            String sellerEmail = correoSesion.toString();

            if (title == null || title.isBlank()
                    || description == null || description.isBlank()) {
                throw new IllegalArgumentException(
                        "El título y la descripción son obligatorios.");
            }

            if (price <= 0) {
                throw new IllegalArgumentException(
                        "El precio debe ser mayor que cero.");
            }

            if (publicationDate == null) {
                throw new IllegalArgumentException(
                        "La fecha de publicación es obligatoria.");
            }

            int numStatus = statusList.indexOf(statusSelected);

            if (numStatus < 0) {
                throw new IllegalArgumentException(
                        "Selecciona un estado válido.");
            }

            File imageFile = convertUploadedFileToFile(uploadedFile);

            BLFacade facade = FacadeBean.getBussinesLogic();

            facade.createSale(
                    title.trim(),
                    description.trim(),
                    numStatus,
                    price,
                    trimDate(publicationDate),
                    sellerEmail,
                    imageFile
            );

            // Refresca el Seller en sesión desde MariaDB para que tenga la nueva venta
            if (sessionBean != null) {
                EntityManager em = JPAUtil.getEntityManager();
                try {
                    Seller actualizado = em.find(Seller.class, sellerEmail);
                    if (actualizado != null) {
                        actualizado.getSales().size();
                        sessionBean.setCurrentSeller(actualizado);
                    }
                } finally {
                    if (em.isOpen()) {
                        em.close();
                    }
                }
            }

            externalContext.getFlash().setKeepMessages(true);
            context.addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_INFO,
                            "Producto creado correctamente.",
                            null));

            return "index?faces-redirect=true";

        } catch (Exception e) {
            context.addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Error al crear el producto: " + e.getMessage(),
                            null));

            return null;
        }
    }

    private File convertUploadedFileToFile(UploadedFile file) {
        if (file == null || file.getSize() == 0) {
            return null;
        }

        try {
            String originalName = Paths.get(file.getFileName())
                    .getFileName().toString();

            String storedName = UUID.randomUUID() + "_" + originalName;

            Path uploadDirectory = Paths.get("uploads");
            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory.resolve(storedName);

            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            return destination.toFile();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "No se pudo guardar la imagen del producto.", e);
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
