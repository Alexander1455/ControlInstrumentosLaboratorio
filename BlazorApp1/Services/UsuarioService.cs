using BlazorApp1.Components.Models;

namespace BlazorApp1.Services;

public class UsuarioService
{
    private readonly BackendClient _backend;

    public UsuarioService(
        BackendClient backend)
    {
        _backend = backend;
    }

    public async Task<List<JhiUserUi>> ListarAsync()
    {
        var usuarios =
            await _backend
                .GetAsync<List<JhiUserUi>>(
                    "api/admin/users?size=100&sort=login,asc"
                );

        return usuarios
            ?? new List<JhiUserUi>();
    }

    public async Task<JhiUserUi?> ObtenerAsync(
        string login)
    {
        return await _backend
            .GetAsync<JhiUserUi>(
                $"api/admin/users/{login}"
            );
    }

    public async Task<JhiUserUi?> RegistrarAsync(
        RegistroUsuarioRequest usuario)
    {
        return await _backend
            .PostAsync<
                RegistroUsuarioRequest,
                JhiUserUi>(
                    "api/usuarios/registrar",
                    usuario
                );
    }

    public async Task<JhiUserUi?> ActualizarAsync(
        string login,
        JhiUserUi usuario)
    {
        return await _backend
            .PutAsync<
                JhiUserUi,
                JhiUserUi>(
                    $"api/admin/users/{login}",
                    usuario
                );
    }
}