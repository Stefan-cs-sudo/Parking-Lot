package org.example.parkinglot.ejb;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.common.CarPhotoDto;
import org.example.parkinglot.entities.Car;
import org.example.parkinglot.entities.CarPhoto;
import org.example.parkinglot.entities.User;




//Enterprise JAAVABEANS  business logic db access layer


import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class CarsBean {

    private static final Logger LOG = Logger.getLogger(CarsBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;  //JPA ENGINE injection(EclipseLink) ,JPQL EclipseLink translates into sql

    List<CarDto> copyCarsToDto(List<Car> cars) {
        CarDto temp;
        List<CarDto> carDtos = new ArrayList<>();
        for (Car car : cars) {
            Long ID= car.getId();

       // transforms CARS->DTOs
             String LicensePlate=car.getLicensePlate();

            String ParkingSpot= car.getParkingSpot();

           String owner= car.getOwner().getUsername();
           carDtos.add(new CarDto(ID,LicensePlate,ParkingSpot,owner));
        }
        return carDtos;
    }


    public List<CarDto> findAllCars() {
        LOG.info("findAllCars");
        try{
          TypedQuery<Car> typedQuery=entityManager.createQuery("SELECT c FROM Car c", Car.class);
          List<Car> cars=typedQuery.getResultList();
          return copyCarsToDto(cars);
        }catch(Exception ex)
        {
            throw new EJBException(ex);
        }
    }

    public CarDto findCarById(Long id) {
        LOG.info("findCarById");
        try {
            // The cleanest way to find by ID in JPA:
            Car car = entityManager.find(Car.class, id);

            if (car != null) {
                return new CarDto(car.getId(), car.getLicensePlate(), car.getParkingSpot(), car.getOwner().getUsername());
            }
            return null;

        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public long countCars() {
        LOG.info("countCars");
        return entityManager.createQuery("SELECT COUNT(c) FROM Car c", Long.class)
                .getSingleResult();
    }

    public void createCar(String licensePlate, String parkingSpot, Long ownerId) {
        LOG.info("createCar");

        try {

            Car car = new Car();
            car.setLicensePlate(licensePlate);
            car.setParkingSpot(parkingSpot);


            User user = entityManager.find(User.class, ownerId);
            car.setOwner(user);


            entityManager.persist(car);

        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public void updateCar(Long id, String licensePlate, String parkingSpot, Long ownerId) {
        LOG.info("updateCar");

        Car car=entityManager.find(Car.class, id);
        car.setLicensePlate(licensePlate);

        User oldUser=car.getOwner();
        oldUser.getCars().remove(car);

        User user=entityManager.find(User.class, ownerId);
        user.getCars().add(car);
        car.setOwner(user);
    }

    public void deleteCarsByIds(Collection<Long> carIds) {
        LOG.info("DeleteCar");

        for(Long carId:carIds){
            Car car=entityManager.find(Car.class, carId);
            entityManager.remove(car);
        }
    }

    public void addPhotoToCar(Long carId, String filename, String fileType, byte[] fileContent) {
        LOG.info("addPhotoToCar");
        CarPhoto photo = new CarPhoto();
        photo.setFilename(filename);
        photo.setFileType(fileType);
        photo.setFileContent(fileContent);
        Car car = entityManager.find(Car.class, carId);
        if (car.getPhoto() != null) {
            entityManager.remove(car.getPhoto());
        }
        car.setPhoto(photo);
        photo.setCar(car);
        entityManager.persist(photo);
    }
    public CarPhotoDto findPhotoByCarId(Integer carId) {
        List<CarPhoto> photos = entityManager
                .createQuery("SELECT p FROM CarPhoto p where p.car.id = :id", CarPhoto.class)
                .setParameter("id", carId)
                .getResultList();
        if (photos.isEmpty()) {
            return null;
        }
        CarPhoto photo = photos.get(0); // the first element
        return new CarPhotoDto(photo.getId(), photo.getFilename(), photo.getFileType(),
                photo.getFileContent());
    }

}
