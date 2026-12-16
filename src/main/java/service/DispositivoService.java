package service;

import dao.DispositivoRepository;
import domain.Dispositivo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DispositivoService {

    @Autowired
    private DispositivoRepository dispositivoRepository;

    public void guardarDispositivo(Dispositivo dispositivo) {
        dispositivoRepository.save(dispositivo);
    }

}
