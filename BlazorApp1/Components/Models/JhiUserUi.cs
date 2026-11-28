namespace BlazorApp1.Components.Models;

public class JhiUserUi
{
    public long Id { get; set; }

    public string Login { get; set; } = "";

    public string Email { get; set; } = "";

    public bool Activated { get; set; }

    public string LangKey { get; set; } = "es";

    public HashSet<string> Authorities { get; set; } = new();

    public string CreatedBy { get; set; } = "";

    public DateTimeOffset? CreatedDate { get; set; }

    public string? LastModifiedBy { get; set; }

    public DateTimeOffset? LastModifiedDate { get; set; }
}