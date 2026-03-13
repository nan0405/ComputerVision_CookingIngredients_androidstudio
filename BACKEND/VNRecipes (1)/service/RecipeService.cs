using VietRecipes.API.Models;
using VietRecipes.API.Repositories;
using System.Collections.Generic;
using System.Threading.Tasks;

namespace VietRecipes.API.Services
{
    public class RecipeService : IRecipeService
    {
        private readonly IRecipeRepository _repo;

        public RecipeService(IRecipeRepository repo)
        {
            _repo = repo;
        }

        public async Task<IEnumerable<Recipe>> GetAllAsync() => await _repo.GetAllAsync();

        public async Task<Recipe> GetByIdAsync(int id) => await _repo.GetByIdAsync(id);

        public async Task<IEnumerable<Recipe>> SearchByIngredientsAsync(string ingredients)
            => await _repo.SearchByIngredientsAsync(ingredients);

        public async Task<Recipe> CreateAsync(Recipe recipe)
        {
            return await _repo.AddAsync(recipe);
        }

        public async Task UpdateAsync(int id, Recipe recipe)
        {
            var existing = await _repo.GetByIdAsync(id);
            if (existing == null) return;
            existing.Title = recipe.Title;
            existing.Ingredients = recipe.Ingredients;
            existing.Steps = recipe.Steps;
            existing.ImageUrl = recipe.ImageUrl;
            await _repo.UpdateAsync(existing);
        }

        public async Task DeleteAsync(int id)
        {
            await _repo.DeleteAsync(id);
        }
    }
}