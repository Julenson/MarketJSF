package web.bean;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import principal.HibernateDataAccess;

public class FacadeBean {

	private static final BLFacade facadeInterface = createFacade();

	private FacadeBean() {
	}

	private static BLFacade createFacade() {
		HibernateDataAccess da = new HibernateDataAccess();
		return new BLFacadeImplementation(da);
	}

	public static BLFacade getBussinesLogic() {
		return facadeInterface;
	}
}
