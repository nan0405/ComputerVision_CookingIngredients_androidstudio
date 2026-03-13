using VietRecipes.API.Models;
using System.Collections.Generic;
using System.Threading.Tasks;

namespace VietRecipes.API.Repositories
{
    public interface IRecipeRepository
    {
        Task<IEnumerable<Recipe>> GetAllAsync();
        Task<Recipe> GetByIdAsync(int id);
        Task<IEnumerable<Recipe>> SearchByIngredientsAsync(string ingredients);
        Task<Recipe> AddAsync(Recipe recipe);
        Task UpdateAsync(Recipe recipe);
        Task DeleteAsync(int id);
    }
}