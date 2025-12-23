

var builder = WebApplication.CreateBuilder(args);
builder.WebHost.UseUrls("https://localhost:5000", "https://192.168.1.60:7178");
builder.Services.AddRazorPages();
builder.Services.AddMvc(o => o.EnableEndpointRouting = false);
builder.Services.AddSwaggerGen(c =>
{
    c.SwaggerDoc("v1", new Microsoft.OpenApi.Models.OpenApiInfo
    {
        Version = "v1",
        Title = "Руководство для использования запросов",
        Description = "Полное руководство для использования запросов находящихся в проекте"
    });
    var fp = Path.Combine(AppContext.BaseDirectory, "Server.xml");
    c.IncludeXmlComments(fp);
});

var app = builder.Build();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error");
    app.UseHsts();
}

app.UseDeveloperExceptionPage();
app.UseStatusCodePages();
app.UseMvcWithDefaultRoute();
app.UseSwagger();
app.UseSwaggerUI(c =>
{
    c.SwaggerEndpoint("/swagger/v1/swagger.json", "Запросы GET");
});
app.UseHttpsRedirection();
app.UseRouting();
app.UseAuthorization();
app.MapRazorPages();
app.Run();
