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

import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class CarsBean {

    private static final Logger LOG = Logger.getLogger(CarsBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    public List<CarDto> findAllCars() {
        LOG.info("findAllCars");
        try {
            TypedQuery<CarDto> typedQuery = entityManager.createQuery(
                    "SELECT new org.example.parkinglot.common.CarDto(" +
                            "c.id, c.licensePlate, c.parkingSpot, c.owner.username, " +
                            "CASE WHEN p.id IS NOT NULL THEN true ELSE false END) " +
                            "FROM Car c LEFT JOIN c.photo p",
                    CarDto.class
            );
            return typedQuery.getResultList();
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public CarDto findCarById(Long carId) {
        LOG.info("findCarById");
        try {
            Car car = entityManager.find(Car.class, carId);
            if (car == null) {
                return null;
            }
            return new CarDto(
                    car.getId(),
                    car.getLicensePlate(),
                    car.getParkingSpot(),
                    car.getOwner().getUsername(),
                    car.getPhoto() != null
            );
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
            car.setLicensePlate(licensePlate != null ? licensePlate.trim().toUpperCase() : null);
            car.setParkingSpot(parkingSpot != null ? parkingSpot.trim() : null);

            User user = entityManager.find(User.class, ownerId);
            if (user != null) {
                user.getCars().add(car);
                car.setOwner(user);
            }

            entityManager.persist(car);
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public void updateCar(Long id, String licensePlate, String parkingSpot, Long ownerId) {
        LOG.info("updateCar");

        Car car = entityManager.find(Car.class, id);
        car.setLicensePlate(licensePlate != null ? licensePlate.trim().toUpperCase() : null);
        car.setParkingSpot(parkingSpot != null ? parkingSpot.trim() : null);

        User oldUser = car.getOwner();
        User newUser = entityManager.find(User.class, ownerId);
        if (oldUser != null && newUser != null && !oldUser.getId().equals(newUser.getId())) {
            oldUser.getCars().remove(car);
            newUser.getCars().add(car);
            car.setOwner(newUser);
        } else if (oldUser == null && newUser != null) {
            newUser.getCars().add(car);
            car.setOwner(newUser);
        }

        try {
            entityManager.flush();
        } catch (jakarta.validation.ConstraintViolationException e) {
            for (jakarta.validation.ConstraintViolation<?> v : e.getConstraintViolations()) {
                LOG.severe("VALIDATION FAILED on " + v.getRootBeanClass().getSimpleName()
                        + "." + v.getPropertyPath()
                        + " | value: '" + v.getInvalidValue()
                        + "' | reason: " + v.getMessage());
            }
            throw e;
        }
    }

    public void deleteCarsByIds(Collection<Long> carIds) {
        LOG.info("DeleteCar");
        for (Long carId : carIds) {
            Car car = entityManager.find(Car.class, carId);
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
            CarPhoto oldPhoto = car.getPhoto();
            car.setPhoto(null);
            entityManager.remove(oldPhoto);
            entityManager.flush();
        }

        car.setPhoto(photo);
        photo.setCar(car);
        entityManager.persist(photo);
    }

    public CarPhotoDto findPhotoByCarId(Integer carId) {
        List<CarPhoto> photos = entityManager
                .createQuery("SELECT p FROM CarPhoto p WHERE p.car.id = :id", CarPhoto.class)
                .setParameter("id", carId.longValue())
                .getResultList();
        if (photos.isEmpty()) {
            return null;
        }
        CarPhoto photo = photos.get(0);
        return new CarPhotoDto(photo.getId(), photo.getFilename(), photo.getFileType(),
                photo.getFileContent());
    }
}