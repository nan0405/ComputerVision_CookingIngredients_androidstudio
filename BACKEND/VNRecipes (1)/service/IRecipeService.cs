using VietRecipes.API.Models;
using System.Collections.Generic;
using System.Threading.Tasks;

namespace VietRecipes.API.Services
{
    public interface IRecipeService
    {
        Task<IEnumerable<Recipe>> GetAllAsync();
        Task<Recipe> GetByIdAsync(int id);
        Task<IEnumerable<Recipe>> SearchByIngredientsAsync(string ingredients);
        Task<Recipe> CreateAsync(Recipe recipe);
        Task UpdateAsync(int id, Recipe recipe);
        Task DeleteAsync(int id);
    }
}