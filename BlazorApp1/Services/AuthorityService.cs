using BlazorApp1.Components.Models;

namespace BlazorApp1.Services;

public class AuthorityService
{
    private readonly BackendClient _backend;

    public AuthorityService(
        BackendClient backend)
    {
        _backend = backend;
    }

    public async Task<List<AuthorityUi>> ListarAsync()
    {
        var authorities =
            await _backend
                .GetAsync<List<AuthorityUi>>(
                    "api/authorities"
                );

        return authorities
            ?? new List<AuthorityUi>();
    }
}