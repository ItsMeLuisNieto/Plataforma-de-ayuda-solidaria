package pe.utp.proyectofinal.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

import pe.utp.proyectofinal.entity.DonacionMonetaria;

public interface DonacionMonetariaRepository extends JpaRepository<DonacionMonetaria, Long> {

    List<DonacionMonetaria> findAllByOrderByFechaRegistroDesc();

    List<DonacionMonetaria> findByEstadoOrderByFechaRegistroDesc(String estado);

    boolean existsByCodigoOperacionAndMetodoPago(String codigoOperacion, String metodoPago);

    @Modifying
    @Transactional
    @Query("DELETE FROM DonacionMonetaria d WHERE d.campana.id = :campanaId")
    void deleteByCampanaId(@Param("campanaId") Long campanaId);

    @Query("select coalesce(sum(d.monto), 0) from DonacionMonetaria d "
            + "where d.campana.id = :campanaId and d.estado = 'VERIFICADO'")
    BigDecimal sumarVerificadoPorCampana(@Param("campanaId") Long campanaId);

    @Query("select coalesce(sum(d.monto), 0) from DonacionMonetaria d where d.estado = 'VERIFICADO'")
    BigDecimal sumarVerificado();
}
