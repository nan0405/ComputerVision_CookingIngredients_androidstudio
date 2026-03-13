using Microsoft.EntityFrameworkCore;
using VietRecipes.API.Models; 
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using VietRecipes.API.Data; 

namespace VietRecipes.API.Repositories
{
    public class RecipeRepository : IRecipeRepository
    {
        private readonly AppDbContext _context;
        public RecipeRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<IEnumerable<Recipe>> GetAllAsync()
        {
            return await _context.Recipes.ToListAsync();
        }

        public async Task<Recipe> GetByIdAsync(int id)
        {
            return await _context.Recipes.FindAsync(id);
        }

        public async Task<IEnumerable<Recipe>> SearchByIngredientsAsync(string ingredients)
        {
            if (string.IsNullOrEmpty(ingredients))
                return await GetAllAsync();

            var list = ingredients.ToLower().Split(',')
                        .Select(x => x.Trim())
                        .Where(x => !string.IsNullOrEmpty(x))
                        .ToList();

            return await _context.Recipes
                .Where(r => list.Any(i => r.Ingredients.ToLower().Contains(i)))
                .ToListAsync();
        }

        public async Task<Recipe> AddAsync(Recipe recipe)
        {
            _context.Recipes.Add(recipe);
            await _context.SaveChangesAsync();
            return recipe;
        }

        public async Task UpdateAsync(Recipe recipe)
        {
            _context.Recipes.Update(recipe);
            await _context.SaveChangesAsync();
        }

        public async Task DeleteAsync(int id)
        {
            var recipe = await _context.Recipes.FindAsync(id);
            if (recipe == null) return;
            _context.Recipes.Remove(recipe);
            await _context.SaveChangesAsync();
        }
    }
}