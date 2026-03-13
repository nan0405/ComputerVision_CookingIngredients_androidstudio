using Microsoft.EntityFrameworkCore;
using VietRecipes.API.Models;

namespace VietRecipes.API.Data
{
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options)
            : base(options)
        { }

        public DbSet<Recipe> Recipes { get; set; }
    }
}