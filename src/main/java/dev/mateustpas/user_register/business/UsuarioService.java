package dev.mateustpas.user_register.business;

import dev.mateustpas.user_register.business.converter.UsuarioConverter;
import dev.mateustpas.user_register.business.dto.EnderecoDTO;
import dev.mateustpas.user_register.business.dto.TelefoneDTO;
import dev.mateustpas.user_register.business.dto.UsuarioDTO;
import dev.mateustpas.user_register.infrastructure.entity.Endereco;
import dev.mateustpas.user_register.infrastructure.entity.Telefone;
import dev.mateustpas.user_register.infrastructure.entity.Usuario;
import dev.mateustpas.user_register.infrastructure.exceptions.ConflictException;
import dev.mateustpas.user_register.infrastructure.exceptions.ResourceNotFoundException;
import dev.mateustpas.user_register.infrastructure.repository.EnderecoRepository;
import dev.mateustpas.user_register.infrastructure.repository.TelefoneRepository;
import dev.mateustpas.user_register.infrastructure.repository.UsuarioRepository;
import dev.mateustpas.user_register.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    //INJEÇÕES DE DEPENDÊNCIAS
    private final UsuarioRepository usuarioRepository;
    private final EnderecoRepository enderecoRepository;
    private final TelefoneRepository telefoneRepository;

    private final UsuarioConverter usuarioConverter;

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;


    public UsuarioDTO salvaUsuario(UsuarioDTO usuarioDTO) {
        verificaEmailRepetido(usuarioDTO.getEmail());
        usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
    }

    public void verificaEmailRepetido(String email) {
        try {
            boolean existe = verificaEmailExistente(email);
            if (existe) {
                throw new ConflictException("Email já cadastrado: " + email);  //Usando o construtor com o Throwable
            }
        }
        catch (ConflictException e) {
            throw new ConflictException("Email já cadastrado", e.getCause()); //Usando o construtor sem o Throwable
        }
    }  //CAPTURA EXCEÇÃO CASO HAJA EMAIL REPETIDO

    public boolean verificaEmailExistente(String email) {

        return usuarioRepository.existsByEmail(email);
    }  //VERIFICA SE O EMAIL EXISTE NO BANCO DE DADOS

    public UsuarioDTO buscaUsuarioPorEmail(String email) {
        try
        {
            return usuarioConverter.paraUsuarioDTO(
                    usuarioRepository.findByEmail(email).orElseThrow(
                    () -> new ResourceNotFoundException("Email não encontrado: " + email)));
        }
        catch (ResourceNotFoundException e)
        {
            throw new ResourceNotFoundException("Email não encontrado " + email);
        }
    }

    public void deletaUsuarioPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
    }

    public UsuarioDTO atualizaDadosUsuario(String token, UsuarioDTO usuarioDTO) {
        String email = jwtUtil.extractUsername(token.substring(7));   //Acha o email do usuário no token

        usuarioDTO.setSenha(usuarioDTO.getSenha() != null ? passwordEncoder.encode(usuarioDTO.getSenha()) : null);     //Codifica a senha novamente
        Usuario usuarioEntity = usuarioRepository.findByEmail(email).orElseThrow(() ->   //Busca o usuario pelo email encontrado
                new ResourceNotFoundException("Email não localizado!"));

        Usuario usuario = usuarioConverter.atualizaUsuario(usuarioDTO, usuarioEntity);    //Preenche usuário atualizado sem lacuans

        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));      //Retorna o usuário atualizado e protegido

    }

    public EnderecoDTO atualizaEnderecoUsuario(Long idEndereco, EnderecoDTO enderecoDTO) {
        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(() ->
                new ResourceNotFoundException("Endereço não localizado!"));

        Endereco endereco = usuarioConverter.atualizaEndereco(enderecoDTO, entity);

        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }

    public TelefoneDTO atualizaTelefoneUsuario(Long idTelefone, TelefoneDTO telefoneDTO) {
        Telefone entity = telefoneRepository.findById(idTelefone).orElseThrow(() ->
                new ResourceNotFoundException("Telefone não localizado!"));

        Telefone telefone = usuarioConverter.atualizaTelefone(telefoneDTO, entity);

        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
    }

    public EnderecoDTO cadastraEndereco(String token, EnderecoDTO enderecoDTO) {
        String email = jwtUtil.extractUsername(token.substring(7));
        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("Email não localizado" + email));

        Endereco endereco = usuarioConverter.paraEnderecoEntity(enderecoDTO, usuario.getId());
        Endereco enderecoEntity = enderecoRepository.save(endereco);
        return usuarioConverter.paraEnderecoDTO(enderecoEntity);
    }

    public TelefoneDTO cadastraTelefone(String token, TelefoneDTO telefoneDTO) {
        String email = jwtUtil.extractUsername(token.substring(7));
        Usuario usuario =  usuarioRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("Email não localizado" + email));

        Telefone telefone = usuarioConverter.paraTelefoneEntity(telefoneDTO, usuario.getId());
        Telefone telefoneEntity = telefoneRepository.save(telefone);
        return usuarioConverter.paraTelefoneDTO(telefoneEntity);
    }
}
